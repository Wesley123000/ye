package com.hayata.ultraman.entity;

import com.hayata.ultraman.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.List;

public class UltraSlashEntity extends Projectile {
    private int life = 0;
    private boolean returning = false;
    private float spin = 0;
    private float damage = 14.0F;

    public UltraSlashEntity(EntityType<? extends UltraSlashEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public UltraSlashEntity(Level level, LivingEntity owner, Vec3 dir, float damage) {
        this(ModEntities.ULTRA_SLASH.get(), level);
        setOwner(owner);
        setPos(owner.getX(), owner.getEyeY() - 0.25, owner.getZ());
        setDeltaMovement(dir.normalize().scale(1.35));
        this.damage = damage;
    }

    public float getSpin() {
        return spin;
    }

    @Override
    public void tick() {
        super.tick();
        life++;
        spin += 45.0F;

        if (level().isClientSide) {
            level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0, 0, 0);
            level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0, 0, 0);
            return;
        }

        Entity owner = getOwner();
        if (life > 18) returning = true;
        if (life > 90 || owner == null || !owner.isAlive()) {
            discard();
            return;
        }

        if (returning) {
            Vec3 toOwner = owner.position().add(0, owner.getBbHeight() * 0.55, 0).subtract(position());
            double dist = toOwner.length();
            if (dist < 1.5) {
                discard();
                return;
            }
            setDeltaMovement(toOwner.normalize().scale(1.45));
        }

        Vec3 mov = getDeltaMovement();
        setPos(getX() + mov.x, getY() + mov.y, getZ() + mov.z);

        AABB hitBox = getBoundingBox().inflate(0.8);
        List<LivingEntity> targets = level().getEntitiesOfClass(LivingEntity.class, hitBox,
                e -> e != owner && e.isAlive());
        for (LivingEntity target : targets) {
            if (owner instanceof Player p) {
                target.hurt(damageSources().playerAttack(p), damage);
            } else {
                target.hurt(damageSources().magic(), damage);
            }
            target.push(mov.x * 0.4, 0.2, mov.z * 0.4);
        }
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        life = tag.getInt("Life");
        returning = tag.getBoolean("Returning");
        damage = tag.getFloat("Damage");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Life", life);
        tag.putBoolean("Returning", returning);
        tag.putFloat("Damage", damage);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
