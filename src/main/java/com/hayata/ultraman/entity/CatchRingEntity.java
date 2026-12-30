package com.hayata.ultraman.entity;

import com.hayata.ultraman.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.List;
import java.util.UUID;

public class CatchRingEntity extends Projectile {
    private int life = 0;
    private UUID trappedTargetId = null;

    public CatchRingEntity(EntityType<? extends CatchRingEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public CatchRingEntity(Level level, LivingEntity owner, Vec3 dir) {
        this(ModEntities.CATCH_RING.get(), level);
        setOwner(owner);
        setPos(owner.getX(), owner.getEyeY() - 0.3, owner.getZ());
        setDeltaMovement(dir.normalize().scale(1.15));
    }

    @Override
    public void tick() {
        super.tick();
        life++;

        if (level().isClientSide) {
            for (int i = 0; i < 6; i++) {
                double a = (life * 0.4) + (i * Math.PI / 3.0);
                level().addParticle(ParticleTypes.GLOW,
                        getX() + Math.cos(a) * 0.85,
                        getY() + 0.15,
                        getZ() + Math.sin(a) * 0.85,
                        0, 0.02, 0);
            }
            return;
        }

        if (life > 120) {
            discard();
            return;
        }

        Entity owner = getOwner();
        if (trappedTargetId != null) {
            List<LivingEntity> found = level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(blockPosition()).inflate(16), e -> trappedTargetId.equals(e.getUUID()));
            if (found.isEmpty() || !found.get(0).isAlive()) {
                discard();
                return;
            }
            LivingEntity target = found.get(0);
            setPos(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
            target.setDeltaMovement(0, Math.min(0, target.getDeltaMovement().y), 0);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 5, false, true));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20, 1, false, true));
            return;
        }

        Vec3 mov = getDeltaMovement();
        setPos(getX() + mov.x, getY() + mov.y, getZ() + mov.z);

        List<LivingEntity> targets = level().getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(0.9), e -> e != owner && e.isAlive());
        if (!targets.isEmpty()) {
            LivingEntity hit = targets.get(0);
            trappedTargetId = hit.getUUID();
            hit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 5, false, true));
            hit.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1, false, true));
            life = Math.max(life, 20);
        }
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        life = tag.getInt("Life");
        if (tag.hasUUID("Trapped")) trappedTargetId = tag.getUUID("Trapped");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Life", life);
        if (trappedTargetId != null) tag.putUUID("Trapped", trappedTargetId);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
