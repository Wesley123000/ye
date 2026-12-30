package com.hayata.ultraman.entity;

import com.hayata.ultraman.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.List;

public class UltraBarrierEntity extends Entity {
    private int life = 0;
    private int maxLife = 120; // 6 seconds

    public UltraBarrierEntity(EntityType<? extends UltraBarrierEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public UltraBarrierEntity(Level level, Vec3 pos, float yRot) {
        this(ModEntities.ULTRA_BARRIER.get(), level);
        setPos(pos.x, pos.y, pos.z);
        setYRot(yRot);
    }

    @Override
    public void tick() {
        super.tick();
        life++;

        if (level().isClientSide) {
            if (life % 2 == 0) {
                level().addParticle(ParticleTypes.GLOW,
                        getX() + (random.nextDouble() - 0.5) * 3.0,
                        getY() + random.nextDouble() * 3.0,
                        getZ() + (random.nextDouble() - 0.5) * 1.2,
                        0, 0.03, 0);
            }
            return;
        }

        if (life >= maxLife) {
            discard();
            return;
        }

        // Deflect / neutralize incoming projectiles hitting the barrier
        AABB box = getBoundingBox().inflate(0.6);
        List<Projectile> projectiles = level().getEntitiesOfClass(Projectile.class, box,
                p -> !(p instanceof UltraSlashEntity) && !(p instanceof CatchRingEntity));
        for (Projectile p : projectiles) {
            Vec3 v = p.getDeltaMovement();
            p.setDeltaMovement(v.scale(-0.85));
            p.hurtMarked = true;
        }
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        life = tag.getInt("Life");
        maxLife = tag.contains("MaxLife") ? tag.getInt("MaxLife") : 120;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Life", life);
        tag.putInt("MaxLife", maxLife);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
