package com.hayata.ultraman.skill;

import com.hayata.ultraman.capability.IUltramanData;
import com.hayata.ultraman.capability.UltramanDataProvider;
import com.hayata.ultraman.entity.CatchRingEntity;
import com.hayata.ultraman.entity.UltraBarrierEntity;
import com.hayata.ultraman.entity.UltraSlashEntity;
import com.hayata.ultraman.init.ModSounds;
import com.hayata.ultraman.network.ModNetwork;
import com.hayata.ultraman.network.VfxPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

public class SkillHandler {
    private static final UUID HEALTH_MOD_ID = UUID.fromString("8a1e7d54-1c2b-4d3e-9a0f-111111111101");
    private static final UUID DAMAGE_MOD_ID = UUID.fromString("8a1e7d54-1c2b-4d3e-9a0f-111111111102");
    private static final UUID SPEED_MOD_ID = UUID.fromString("8a1e7d54-1c2b-4d3e-9a0f-111111111103");
    private static final UUID KNOCKBACK_MOD_ID = UUID.fromString("8a1e7d54-1c2b-4d3e-9a0f-111111111104");

    // Action animation IDs used by client GeckoLib controller
    public static final int ANIM_NONE = 0;
    public static final int ANIM_LEFT_PUNCH = 1;
    public static final int ANIM_RIGHT_PUNCH = 2;
    public static final int ANIM_KICK = 3;
    public static final int ANIM_ULTRA_SLASH = 4;
    public static final int ANIM_YATSUZAKI_FIRE = 5;
    public static final int ANIM_ULTRA_CHOP = 6;
    public static final int ANIM_CATCH_RINGS = 7;
    public static final int ANIM_ULTRA_BARRIER = 8;
    public static final int ANIM_TELEPORT = 9;
    public static final int ANIM_GROW = 10;
    public static final int ANIM_SHRINK = 11;

    public static void transform(ServerPlayer player, IUltramanData data) {
        data.resetForTransform();
        applyStats(player, data);
        player.setHealth(player.getMaxHealth());
        player.getAbilities().mayfly = true;
        player.onUpdateAbilities();

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.TRANSFORM.get(), SoundSource.PLAYERS, 1.3F, 1.0F);
        ModNetwork.sendVfxAround(player, VfxPacket.VFX_LIGHT_PILLAR,
                player.getX(), player.getY(), player.getZ(), 0, 0, 0, 1.5F);
        ModNetwork.sendVfxAround(player, VfxPacket.VFX_SHOCKWAVE,
                player.getX(), player.getY() + 0.1, player.getZ(), 0, 0, 0, 2.5F);

        player.displayClientMessage(Component.translatable("message.hayata.transformed"), true);
        player.refreshDimensions();
        ModNetwork.syncToPlayer(player, data);
    }

    public static void revert(ServerPlayer player, IUltramanData data, boolean timerExpired) {
        data.resetForRevert();
        removeStats(player);
        if (!player.isCreative() && !player.isSpectator()) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
        ModNetwork.sendVfxAround(player, VfxPacket.VFX_REVERT_DISSOLVE,
                player.getX(), player.getY() + 1.0, player.getZ(), 0, 0, 0, 1.2F);

        if (timerExpired) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 0));
            player.displayClientMessage(Component.translatable("message.hayata.timer_expired"), true);
        } else {
            player.displayClientMessage(Component.translatable("message.hayata.reverted"), true);
        }
        player.refreshDimensions();
        ModNetwork.syncToPlayer(player, data);
    }

    public static void applyStats(ServerPlayer player, IUltramanData data) {
        removeStats(player);
        boolean giant = data.isGiant();
        double healthBonus = giant ? 100.0 : 60.0;
        double dmgBonus = giant ? 16.0 : 10.0;
        double speedBonus = giant ? 0.05 : 0.07;

        addMod(player.getAttribute(Attributes.MAX_HEALTH), HEALTH_MOD_ID, "hayata_health", healthBonus, AttributeModifier.Operation.ADDITION);
        addMod(player.getAttribute(Attributes.ATTACK_DAMAGE), DAMAGE_MOD_ID, "hayata_damage", dmgBonus, AttributeModifier.Operation.ADDITION);
        addMod(player.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_MOD_ID, "hayata_speed", speedBonus, AttributeModifier.Operation.ADDITION);
        addMod(player.getAttribute(Attributes.KNOCKBACK_RESISTANCE), KNOCKBACK_MOD_ID, "hayata_kb", giant ? 0.9 : 0.5, AttributeModifier.Operation.ADDITION);
    }

    public static void removeStats(ServerPlayer player) {
        removeMod(player.getAttribute(Attributes.MAX_HEALTH), HEALTH_MOD_ID);
        removeMod(player.getAttribute(Attributes.ATTACK_DAMAGE), DAMAGE_MOD_ID);
        removeMod(player.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_MOD_ID);
        removeMod(player.getAttribute(Attributes.KNOCKBACK_RESISTANCE), KNOCKBACK_MOD_ID);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void addMod(AttributeInstance inst, UUID id, String name, double amt, AttributeModifier.Operation op) {
        if (inst != null && inst.getModifier(id) == null) {
            inst.addTransientModifier(new AttributeModifier(id, name, amt, op));
        }
    }

    private static void removeMod(AttributeInstance inst, UUID id) {
        if (inst != null) inst.removeModifier(id);
    }

    public static void onSkillPress(ServerPlayer player, SkillType skill) {
        player.getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(data -> {
            if (!data.isTransformed()) return;
            if (data.getCooldown(skill) > 0 && skill != SkillType.SPACIUM_BEAM && skill != SkillType.YATSUZAKI_KOURIN) {
                return;
            }
            switch (skill) {
                case SPACIUM_BEAM -> {
                    if (data.getCooldown(skill) <= 0) {
                        data.setSpaciumActive(true);
                        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                                ModSounds.BEAM.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                    }
                }
                case ULTRA_SLASH -> castUltraSlash(player, data);
                case YATSUZAKI_KOURIN -> {
                    if (data.getCooldown(skill) <= 0) {
                        data.setYatsuzakiCharging(true);
                        data.setYatsuzakiChargeTicks(0);
                    }
                }
                case ULTRA_CHOP -> castUltraChop(player, data);
                case CATCH_RINGS -> castCatchRings(player, data);
                case ULTRA_BARRIER -> castUltraBarrier(player, data);
                case TELEPORT -> castTeleport(player, data);
                case SIZE_CHANGE -> toggleSizeChange(player, data);
            }
            ModNetwork.syncToPlayer(player, data);
        });
    }

    public static void onSkillRelease(ServerPlayer player, SkillType skill) {
        player.getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(data -> {
            if (!data.isTransformed()) return;
            if (skill == SkillType.SPACIUM_BEAM && data.isSpaciumActive()) {
                data.setSpaciumActive(false);
                data.setCooldown(SkillType.SPACIUM_BEAM, SkillType.SPACIUM_BEAM.getCooldownTicks());
            } else if (skill == SkillType.YATSUZAKI_KOURIN && data.isYatsuzakiCharging()) {
                boolean fullCharge = data.getYatsuzakiChargeTicks() >= 40; // 2 seconds
                data.setYatsuzakiCharging(false);
                data.setYatsuzakiChargeTicks(0);
                if (fullCharge) {
                    fireYatsuzakiKourin(player, data);
                }
            }
            ModNetwork.syncToPlayer(player, data);
        });
    }

    public static void fireSpaciumBeamTick(ServerPlayer player, IUltramanData data) {
        ServerLevel level = player.serverLevel();
        double range = data.isGiant() ? 38.0 : 24.0;
        Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(0.8));
        Vec3 dir = player.getLookAngle().normalize();
        Vec3 end = start.add(dir.scale(range));

        for (double d = 1.0; d <= range; d += 1.0) {
            Vec3 p = start.add(dir.scale(d));
            BlockPos bp = BlockPos.containing(p);
            BlockState state = level.getBlockState(bp);
            if (!state.isAir()) {
                float hardness = state.getDestroySpeed(level, bp);
                if (hardness >= 0 && hardness <= 2.5F) {
                    level.destroyBlock(bp, true, player);
                } else if (hardness > 2.5F) {
                    end = p;
                    break;
                }
            }
            AABB box = new AABB(p, p).inflate(data.isGiant() ? 1.8 : 0.9);
            List<LivingEntity> hit = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
            for (LivingEntity target : hit) {
                target.hurt(player.damageSources().playerAttack(player), data.isGiant() ? 8.0F : 4.5F);
                target.setSecondsOnFire(2);
                ModNetwork.sendVfxAround(player, VfxPacket.VFX_IMPACT, target.getX(), target.getY() + 1.0, target.getZ(), 0, 0, 0, 0.8F);
            }
        }
        ModNetwork.sendVfxAround(player, VfxPacket.VFX_BEAM, start.x, start.y, start.z, end.x, end.y, end.z, data.isGiant() ? 2.0F : 1.0F);
        if (player.tickCount % 3 == 0) {
            data.setTimerTicks(data.getTimerTicks() - 1);
        }
    }

    private static void castUltraSlash(ServerPlayer player, IUltramanData data) {
        data.setCooldown(SkillType.ULTRA_SLASH, SkillType.ULTRA_SLASH.getCooldownTicks());
        data.setActionAnimId(ANIM_ULTRA_SLASH);
        data.setActionAnimTicks(13);
        UltraSlashEntity disc = new UltraSlashEntity(player.level(), player, player.getLookAngle(),
                data.isGiant() ? 24.0F : 14.0F);
        player.level().addFreshEntity(disc);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.SLASH.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    public static void fireYatsuzakiKourin(ServerPlayer player, IUltramanData data) {
        data.setCooldown(SkillType.YATSUZAKI_KOURIN, SkillType.YATSUZAKI_KOURIN.getCooldownTicks());
        data.setActionAnimId(ANIM_YATSUZAKI_FIRE);
        data.setActionAnimTicks(14);
        ServerLevel level = player.serverLevel();
        Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(1.0));
        Vec3 dir = player.getLookAngle().normalize();
        double range = data.isGiant() ? 48.0 : 32.0;
        Vec3 end = start.add(dir.scale(range));

        for (double d = 1.0; d <= range; d += 1.0) {
            Vec3 p = start.add(dir.scale(d));
            BlockPos bp = BlockPos.containing(p);
            BlockState state = level.getBlockState(bp);
            if (!state.isAir()) {
                float hardness = state.getDestroySpeed(level, bp);
                if (hardness >= 0 && hardness <= 4.0F) {
                    level.destroyBlock(bp, true, player);
                } else if (hardness > 4.0F) {
                    end = p;
                    break;
                }
            }
            AABB box = new AABB(p, p).inflate(data.isGiant() ? 2.6 : 1.5);
            List<LivingEntity> hit = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
            for (LivingEntity target : hit) {
                target.hurt(player.damageSources().playerAttack(player), data.isGiant() ? 42.0F : 28.0F);
                target.setSecondsOnFire(5);
                ModNetwork.sendVfxAround(player, VfxPacket.VFX_IMPACT, target.getX(), target.getY() + 1.0, target.getZ(), 0, 0, 0, 1.8F);
            }
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.BEAM.get(), SoundSource.PLAYERS, 1.5F, 0.78F);
        ModNetwork.sendVfxAround(player, VfxPacket.VFX_BEAM, start.x, start.y, start.z, end.x, end.y, end.z, data.isGiant() ? 3.0F : 1.8F);
        ModNetwork.sendVfxAround(player, VfxPacket.VFX_SHOCKWAVE, end.x, end.y, end.z, 0, 0, 0, 3.0F);
    }

    private static void castUltraChop(ServerPlayer player, IUltramanData data) {
        data.setCooldown(SkillType.ULTRA_CHOP, SkillType.ULTRA_CHOP.getCooldownTicks());
        data.setActionAnimId(ANIM_ULTRA_CHOP);
        data.setActionAnimTicks(10);
        Vec3 forward = player.getLookAngle().normalize();
        Vec3 center = player.getEyePosition().add(forward.scale(data.isGiant() ? 4.5 : 2.5));
        AABB box = new AABB(center, center).inflate(data.isGiant() ? 3.0 : 1.8);
        List<LivingEntity> hit = player.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
        for (LivingEntity target : hit) {
            target.hurt(player.damageSources().playerAttack(player), data.isGiant() ? 22.0F : 13.0F);
            target.push(forward.x * 0.9, 0.35, forward.z * 0.9);
            ModNetwork.sendVfxAround(player, VfxPacket.VFX_IMPACT, target.getX(), target.getY() + 1.0, target.getZ(), 0, 0, 0, 1.0F);
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.CHOP.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void castCatchRings(ServerPlayer player, IUltramanData data) {
        data.setCooldown(SkillType.CATCH_RINGS, SkillType.CATCH_RINGS.getCooldownTicks());
        data.setActionAnimId(ANIM_CATCH_RINGS);
        data.setActionAnimTicks(13);
        CatchRingEntity ring = new CatchRingEntity(player.level(), player, player.getLookAngle());
        player.level().addFreshEntity(ring);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.SLASH.get(), SoundSource.PLAYERS, 0.9F, 1.35F);
    }

    private static void castUltraBarrier(ServerPlayer player, IUltramanData data) {
        data.setCooldown(SkillType.ULTRA_BARRIER, SkillType.ULTRA_BARRIER.getCooldownTicks());
        data.setActionAnimId(ANIM_ULTRA_BARRIER);
        data.setActionAnimTicks(15);
        Vec3 pos = player.position().add(player.getLookAngle().multiply(1, 0, 1).normalize().scale(2.6));
        UltraBarrierEntity barrier = new UltraBarrierEntity(player.level(), pos, player.getYRot());
        player.level().addFreshEntity(barrier);
        player.level().playSound(null, pos.x, pos.y + 1.5, pos.z,
                ModSounds.BARRIER.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
        ModNetwork.sendVfxAround(player, VfxPacket.VFX_BARRIER_BURST, pos.x, pos.y + 1.5, pos.z, 0, 0, 0, 1.5F);
    }

    private static void castTeleport(ServerPlayer player, IUltramanData data) {
        data.setCooldown(SkillType.TELEPORT, SkillType.TELEPORT.getCooldownTicks());
        data.setActionAnimId(ANIM_TELEPORT);
        data.setActionAnimTicks(8);
        Vec3 start = player.position();
        Vec3 dir = player.getLookAngle().normalize();
        double dist = data.isGiant() ? 16.0 : 10.0;
        Vec3 dest = start.add(dir.scale(dist));
        if (!player.level().getBlockState(BlockPos.containing(dest)).isAir()) {
            dest = start.add(dir.scale(dist * 0.5));
        }
        ModNetwork.sendVfxAround(player, VfxPacket.VFX_AFTERIMAGE, start.x, start.y + 1.0, start.z, dest.x, dest.y + 1.0, dest.z, 1.0F);
        player.teleportTo(dest.x, dest.y, dest.z);
        player.level().playSound(null, dest.x, dest.y, dest.z,
                ModSounds.TELEPORT.get(), SoundSource.PLAYERS, 1.1F, 1.0F);
    }

    private static void toggleSizeChange(ServerPlayer player, IUltramanData data) {
        data.setCooldown(SkillType.SIZE_CHANGE, SkillType.SIZE_CHANGE.getCooldownTicks());
        boolean newGiant = !data.isGiant();
        data.setGiant(newGiant);
        data.setSizeAnimTicks(17);
        data.setActionAnimId(newGiant ? ANIM_GROW : ANIM_SHRINK);
        data.setActionAnimTicks(17);
        applyStats(player, data);
        player.refreshDimensions();
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                newGiant ? ModSounds.TRANSFORM.get() : ModSounds.TELEPORT.get(), SoundSource.PLAYERS, 1.2F, newGiant ? 0.72F : 1.2F);
        ModNetwork.sendVfxAround(player, VfxPacket.VFX_SHOCKWAVE, player.getX(), player.getY() + 0.2, player.getZ(), 0, 0, 0, newGiant ? 4.0F : 1.5F);
        player.displayClientMessage(Component.translatable(newGiant ? "message.hayata.giant_on" : "message.hayata.giant_off"), true);
    }

    public static void setBlocking(ServerPlayer player, boolean blocking) {
        player.getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(data -> {
            if (!data.isTransformed()) return;
            data.setBlocking(blocking);
            ModNetwork.syncToPlayer(player, data);
        });
    }

    public static void performPunchCombo(ServerPlayer player) {
        player.getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(data -> {
            if (!data.isTransformed()) return;
            int step = data.getComboStep() % 3;
            data.setComboStep(step + 1);
            data.setComboResetTicks(22);
            data.setActionAnimId(step == 0 ? ANIM_LEFT_PUNCH : (step == 1 ? ANIM_RIGHT_PUNCH : ANIM_KICK));
            data.setActionAnimTicks(step == 2 ? 9 : 7);

            float dmg = (step == 2 ? 12.0F : 8.0F) * (data.isGiant() ? 1.8F : 1.0F);
            Vec3 forward = player.getLookAngle().normalize();
            Vec3 center = player.getEyePosition().add(forward.scale(data.isGiant() ? 4.0 : 2.2));
            AABB box = new AABB(center, center).inflate(data.isGiant() ? 2.5 : 1.4);
            List<LivingEntity> hit = player.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
            for (LivingEntity target : hit) {
                target.hurt(player.damageSources().playerAttack(player), dmg);
                target.push(forward.x * (step == 2 ? 1.0 : 0.45), step == 2 ? 0.35 : 0.15, forward.z * (step == 2 ? 1.0 : 0.45));
            }
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.PUNCH.get(), SoundSource.PLAYERS, 0.9F, step == 2 ? 0.85F : 1.05F);
            ModNetwork.syncToPlayer(player, data);
        });
    }

    public static void toggleFlight(ServerPlayer player) {
        player.getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(data -> {
            if (!data.isTransformed()) return;
            boolean next = !data.isFlightActive();
            data.setFlightActive(next);
            player.getAbilities().mayfly = true;
            player.getAbilities().flying = next;
            player.onUpdateAbilities();
            ModNetwork.syncToPlayer(player, data);
        });
    }
}
