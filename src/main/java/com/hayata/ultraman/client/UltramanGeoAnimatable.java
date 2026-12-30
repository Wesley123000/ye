package com.hayata.ultraman.client;

import com.hayata.ultraman.capability.IUltramanData;
import com.hayata.ultraman.skill.SkillHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtils;

public class UltramanGeoAnimatable implements GeoAnimatable {
    private static final RawAnimation TRANSFORM_RISE = RawAnimation.begin().thenPlay("animation.hayata.transform_rise");
    private static final RawAnimation CROUCH_LAND = RawAnimation.begin().thenPlay("animation.hayata.crouch_land");
    private static final RawAnimation REVERT = RawAnimation.begin().thenPlay("animation.hayata.revert");
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.hayata.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.hayata.walk");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.hayata.run");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlay("animation.hayata.jump");
    private static final RawAnimation FALL = RawAnimation.begin().thenLoop("animation.hayata.fall");
    private static final RawAnimation SWIM = RawAnimation.begin().thenLoop("animation.hayata.swim");
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("animation.hayata.fly");
    private static final RawAnimation LEFT_PUNCH = RawAnimation.begin().thenPlay("animation.hayata.left_punch");
    private static final RawAnimation RIGHT_PUNCH = RawAnimation.begin().thenPlay("animation.hayata.right_punch");
    private static final RawAnimation KICK = RawAnimation.begin().thenPlay("animation.hayata.kick");
    private static final RawAnimation BLOCK = RawAnimation.begin().thenLoop("animation.hayata.block");
    private static final RawAnimation DODGE_ROLL = RawAnimation.begin().thenPlay("animation.hayata.dodge_roll");
    private static final RawAnimation HURT = RawAnimation.begin().thenPlay("animation.hayata.hurt");
    private static final RawAnimation DEATH = RawAnimation.begin().thenPlayAndHold("animation.hayata.death");
    private static final RawAnimation SPACIUM_BEAM = RawAnimation.begin().thenLoop("animation.hayata.spacium_beam");
    private static final RawAnimation ULTRA_SLASH = RawAnimation.begin().thenPlay("animation.hayata.ultra_slash");
    private static final RawAnimation YATSUZAKI_CHARGE = RawAnimation.begin().thenLoop("animation.hayata.yatsuzaki_charge");
    private static final RawAnimation YATSUZAKI_FIRE = RawAnimation.begin().thenPlay("animation.hayata.yatsuzaki_fire");
    private static final RawAnimation ULTRA_CHOP = RawAnimation.begin().thenPlay("animation.hayata.ultra_chop");
    private static final RawAnimation CATCH_RINGS = RawAnimation.begin().thenPlay("animation.hayata.catch_rings");
    private static final RawAnimation ULTRA_BARRIER = RawAnimation.begin().thenPlay("animation.hayata.ultra_barrier");
    private static final RawAnimation TELEPORT = RawAnimation.begin().thenPlay("animation.hayata.teleport");
    private static final RawAnimation GROW = RawAnimation.begin().thenPlay("animation.hayata.grow");
    private static final RawAnimation SHRINK = RawAnimation.begin().thenPlay("animation.hayata.shrink");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final int entityId;

    public UltramanGeoAnimatable(int entityId) {
        this.entityId = entityId;
    }

    public int getEntityId() {
        return entityId;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main_controller", 2, this::predicate));
    }

    private PlayState predicate(AnimationState<UltramanGeoAnimatable> state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return PlayState.STOP;
        if (!(mc.level.getEntity(entityId) instanceof Player player)) return PlayState.STOP;

        IUltramanData data = ClientUltramanState.getState(entityId);

        if (!player.isAlive()) {
            return state.setAndContinue(DEATH);
        }
        if (data.getRevertAnimTicks() > 0) {
            return state.setAndContinue(REVERT);
        }
        if (data.getTransformAnimTicks() > 0) {
            return state.setAndContinue(TRANSFORM_RISE);
        }
        if (data.getCrouchLandTicks() > 0) {
            return state.setAndContinue(CROUCH_LAND);
        }
        if (data.isSpaciumActive()) {
            return state.setAndContinue(SPACIUM_BEAM);
        }
        if (data.isYatsuzakiCharging()) {
            return state.setAndContinue(YATSUZAKI_CHARGE);
        }
        if (data.getActionAnimTicks() > 0) {
            return switch (data.getActionAnimId()) {
                case SkillHandler.ANIM_LEFT_PUNCH -> state.setAndContinue(LEFT_PUNCH);
                case SkillHandler.ANIM_RIGHT_PUNCH -> state.setAndContinue(RIGHT_PUNCH);
                case SkillHandler.ANIM_KICK -> state.setAndContinue(KICK);
                case SkillHandler.ANIM_ULTRA_SLASH -> state.setAndContinue(ULTRA_SLASH);
                case SkillHandler.ANIM_YATSUZAKI_FIRE -> state.setAndContinue(YATSUZAKI_FIRE);
                case SkillHandler.ANIM_ULTRA_CHOP -> state.setAndContinue(ULTRA_CHOP);
                case SkillHandler.ANIM_CATCH_RINGS -> state.setAndContinue(CATCH_RINGS);
                case SkillHandler.ANIM_ULTRA_BARRIER -> state.setAndContinue(ULTRA_BARRIER);
                case SkillHandler.ANIM_TELEPORT -> state.setAndContinue(TELEPORT);
                case SkillHandler.ANIM_GROW -> state.setAndContinue(GROW);
                case SkillHandler.ANIM_SHRINK -> state.setAndContinue(SHRINK);
                default -> state.setAndContinue(IDLE);
            };
        }
        if (data.isBlocking()) {
            return state.setAndContinue(BLOCK);
        }
        if (player.hurtTime > 0) {
            return state.setAndContinue(HURT);
        }
        if (data.isFlightActive() || player.getAbilities().flying) {
            return state.setAndContinue(FLY);
        }
        if (player.isInWater()) {
            return state.setAndContinue(SWIM);
        }
        if (!player.onGround()) {
            if (player.getDeltaMovement().y > 0.1) {
                return state.setAndContinue(JUMP);
            }
            return state.setAndContinue(FALL);
        }
        if (player.isShiftKeyDown() && state.isMoving()) {
            return state.setAndContinue(DODGE_ROLL);
        }
        if (player.isSprinting() && state.isMoving()) {
            return state.setAndContinue(RUN);
        }
        if (player.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
            return state.setAndContinue(WALK);
        }
        return state.setAndContinue(IDLE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object object) {
        return RenderUtils.getCurrentTick();
    }
}
