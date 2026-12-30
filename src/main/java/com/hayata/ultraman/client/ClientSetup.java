package com.hayata.ultraman.client;

import com.hayata.ultraman.UltramanMod;
import com.hayata.ultraman.client.render.CatchRingRenderer;
import com.hayata.ultraman.client.render.UltraBarrierRenderer;
import com.hayata.ultraman.client.render.UltraSlashRenderer;
import com.hayata.ultraman.init.ModEntities;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UltramanMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ULTRA_SLASH.get(), UltraSlashRenderer::new);
        event.registerEntityRenderer(ModEntities.CATCH_RING.get(), CatchRingRenderer::new);
        event.registerEntityRenderer(ModEntities.ULTRA_BARRIER.get(), UltraBarrierRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        for (KeyMapping km : KeyBindings.ALL_SKILLS) {
            event.register(km);
        }
    }

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("ultraman_hud", HudOverlay.ULTRAMAN_HUD);
    }
}
