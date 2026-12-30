package com.hayata.ultraman.client;

import com.hayata.ultraman.UltramanMod;
import com.hayata.ultraman.capability.IUltramanData;
import com.hayata.ultraman.init.ModItems;
import com.hayata.ultraman.network.ModNetwork;
import com.hayata.ultraman.network.SkillActionPacket;
import com.hayata.ultraman.skill.SkillType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UltramanMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents {
    private static final UltramanGeoRenderer ULTRAMAN_RENDERER = new UltramanGeoRenderer();
    private static final boolean[] KEY_WAS_DOWN = new boolean[SkillType.values().length];
    private static boolean blockWasDown = false;
    private static long lastJumpPressMs = 0;
    private static boolean jumpWasDown = false;

    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        IUltramanData data = ClientUltramanState.getState(player.getId());
        if (data.isTransformed() || data.getRevertAnimTicks() > 0) {
            event.setCanceled(true);
            UltramanGeoAnimatable anim = ClientUltramanState.getAnimatable(player.getId());
            ULTRAMAN_RENDERER.renderForPlayer(
                    player,
                    anim,
                    event.getPartialTick(),
                    event.getPoseStack(),
                    event.getMultiBufferSource(),
                    event.getPackedLight(),
                    data.isGiant()
            );
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        IUltramanData data = ClientUltramanState.getLocalPlayerState();
        if (!data.isTransformed()) return;

        // Poll all 8 skill keybindings (supports hold for Spacium Beam R and Yatsuzaki Kourin H)
        SkillType[] skills = SkillType.values();
        for (int i = 0; i < skills.length; i++) {
            boolean down = KeyBindings.ALL_SKILLS[i].isDown();
            if (down && !KEY_WAS_DOWN[i]) {
                ModNetwork.CHANNEL.sendToServer(new SkillActionPacket(SkillActionPacket.Action.SKILL_PRESS, i));
            } else if (!down && KEY_WAS_DOWN[i]) {
                ModNetwork.CHANNEL.sendToServer(new SkillActionPacket(SkillActionPacket.Action.SKILL_RELEASE, i));
            }
            KEY_WAS_DOWN[i] = down;
        }

        // Right click hold = block when transformed (unless holding Beta Capsule to revert)
        boolean holdingCapsule = mc.player.getMainHandItem().is(ModItems.BETA_CAPSULE.get())
                || mc.player.getOffhandItem().is(ModItems.BETA_CAPSULE.get());
        boolean blockDown = mc.options.keyUse.isDown() && !holdingCapsule;
        if (blockDown && !blockWasDown) {
            ModNetwork.CHANNEL.sendToServer(new SkillActionPacket(SkillActionPacket.Action.BLOCK_START, 0));
        } else if (!blockDown && blockWasDown) {
            ModNetwork.CHANNEL.sendToServer(new SkillActionPacket(SkillActionPacket.Action.BLOCK_END, 0));
        }
        blockWasDown = blockDown;

        // Double-tap jump toggles flight
        boolean jumpDown = mc.options.keyJump.isDown();
        if (jumpDown && !jumpWasDown) {
            long now = System.currentTimeMillis();
            if (now - lastJumpPressMs < 320L) {
                ModNetwork.CHANNEL.sendToServer(new SkillActionPacket(SkillActionPacket.Action.TOGGLE_FLIGHT, 0));
                lastJumpPressMs = 0;
            } else {
                lastJumpPressMs = now;
            }
        }
        jumpWasDown = jumpDown;
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        IUltramanData data = ClientUltramanState.getLocalPlayerState();
        if (!data.isTransformed()) return;

        // Left click transformed = punch combo
        if (event.isAttack()) {
            ModNetwork.CHANNEL.sendToServer(new SkillActionPacket(SkillActionPacket.Action.PUNCH_COMBO, 0));
        }
    }
}
