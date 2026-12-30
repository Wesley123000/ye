package com.hayata.ultraman.event;

import com.hayata.ultraman.UltramanMod;
import com.hayata.ultraman.capability.IUltramanData;
import com.hayata.ultraman.capability.UltramanDataProvider;
import com.hayata.ultraman.init.ModSounds;
import com.hayata.ultraman.network.ModNetwork;
import com.hayata.ultraman.network.VfxPacket;
import com.hayata.ultraman.skill.SkillHandler;
import com.hayata.ultraman.skill.SkillType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UltramanMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {
    private static final ResourceLocation CAP_ID = new ResourceLocation(UltramanMod.MODID, "ultraman_data");

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            UltramanDataProvider provider = new UltramanDataProvider();
            event.addCapability(CAP_ID, provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) return;
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(oldData ->
                event.getEntity().getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(newData ->
                        newData.copyFrom(oldData)));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            sp.getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(data -> {
                if (data.isTransformed()) {
                    SkillHandler.applyStats(sp, data);
                    sp.getAbilities().mayfly = true;
                    sp.onUpdateAbilities();
                }
                ModNetwork.syncToPlayer(sp, data);
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            target.getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(data ->
                    ModNetwork.syncToPlayer(target, data));
        }
    }

    @SubscribeEvent
    public static void onEntitySize(EntityEvent.Size event) {
        if (event.getEntity() instanceof Player player) {
            player.getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(data -> {
                if (data.isTransformed()) {
                    float height = data.isGiant() ? 12.0F : 3.0F;
                    float width = data.isGiant() ? 2.4F : 0.75F;
                    event.setNewSize(EntityDimensions.fixed(width, height));
                    event.setNewEyeHeight(data.isGiant() ? 10.6F : 2.65F);
                }
            });
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player) {
            player.getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(data -> {
                if (data.isTransformed()) {
                    event.setCanceled(true);
                }
            });
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof Player player) {
            player.getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(data -> {
                if (data.isTransformed() && data.isBlocking()) {
                    event.setAmount(event.getAmount() * 0.2F);
                }
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        player.getCapability(UltramanDataProvider.ULTRAMAN_DATA).ifPresent(data -> {
            if (data.getRevertAnimTicks() > 0) {
                data.setRevertAnimTicks(data.getRevertAnimTicks() - 1);
            }
            if (!data.isTransformed()) return;

            // Tick cooldowns
            for (SkillType s : SkillType.values()) {
                int cd = data.getCooldown(s);
                if (cd > 0) data.setCooldown(s, cd - 1);
            }

            // Transform rise -> crouch land -> land sound + shockwave
            if (data.getTransformAnimTicks() > 0) {
                data.setTransformAnimTicks(data.getTransformAnimTicks() - 1);
                if (data.getTransformAnimTicks() == 0) {
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            ModSounds.LAND.get(), SoundSource.PLAYERS, 1.4F, 1.0F);
                    ModNetwork.sendVfxAround(player, VfxPacket.VFX_SHOCKWAVE,
                            player.getX(), player.getY() + 0.1, player.getZ(), 0, 0, 0, 3.0F);
                }
            } else if (data.getCrouchLandTicks() > 0) {
                data.setCrouchLandTicks(data.getCrouchLandTicks() - 1);
            }

            if (data.getSizeAnimTicks() > 0) data.setSizeAnimTicks(data.getSizeAnimTicks() - 1);
            if (data.getActionAnimTicks() > 0) {
                data.setActionAnimTicks(data.getActionAnimTicks() - 1);
                if (data.getActionAnimTicks() == 0) data.setActionAnimId(SkillHandler.ANIM_NONE);
            }
            if (data.getComboResetTicks() > 0) {
                data.setComboResetTicks(data.getComboResetTicks() - 1);
                if (data.getComboResetTicks() == 0) data.setComboStep(0);
            }

            // Active Spacium Beam hold
            if (data.isSpaciumActive()) {
                SkillHandler.fireSpaciumBeamTick(player, data);
            }

            // Yatsuzaki Kourin 2-second charge
            if (data.isYatsuzakiCharging()) {
                int ct = data.getYatsuzakiChargeTicks() + 1;
                data.setYatsuzakiChargeTicks(ct);
                if (ct % 10 == 0) {
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            ModSounds.TIMER_BEEP.get(), SoundSource.PLAYERS, 0.7F, 0.9F + (ct / 40.0F) * 0.5F);
                }
            }

            // Giant mode footsteps sound
            if (data.isGiant() && player.onGround() && player.getDeltaMovement().horizontalDistanceSqr() > 0.008) {
                int st = data.getStepSoundTicks() + 1;
                if (st >= 16) {
                    st = 0;
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            ModSounds.GIANT_STEP.get(), SoundSource.PLAYERS, 1.3F, 0.85F);
                }
                data.setStepSoundTicks(st);
            }

            // Sync flight state
            data.setFlightActive(player.getAbilities().flying);

            // Color Timer countdown (3x faster in Giant mode)
            int drain = data.isGiant() ? 3 : 1;
            data.setTimerTicks(data.getTimerTicks() - drain);

            // Last 30s red blinking & faster beep
            if (data.isTimerRed()) {
                int beepPeriod = data.getTimerTicks() <= 200 ? 10 : 20;
                int bc = data.getBeepCounter() + 1;
                if (bc >= beepPeriod) {
                    bc = 0;
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            ModSounds.TIMER_BEEP.get(), SoundSource.PLAYERS, 0.85F, data.getTimerTicks() <= 200 ? 1.18F : 1.0F);
                    ModNetwork.sendVfxAround(player, VfxPacket.VFX_RED_GLOW,
                            player.getX(), player.getY() + (data.isGiant() ? 7.5 : 2.1), player.getZ(), 0, 0, 0, data.isGiant() ? 2.5F : 1.0F);
                }
                data.setBeepCounter(bc);
            }

            // Auto-revert with weakness when Color Timer expires
            if (data.getTimerTicks() <= 0) {
                SkillHandler.revert(player, data, true);
                return;
            }

            // Periodic sync every 2 ticks
            if (player.tickCount % 2 == 0) {
                ModNetwork.syncToPlayer(player, data);
            }
        });
    }
}
