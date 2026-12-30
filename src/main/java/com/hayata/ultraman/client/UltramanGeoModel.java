package com.hayata.ultraman.client;

import com.hayata.ultraman.UltramanMod;
import com.hayata.ultraman.capability.IUltramanData;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class UltramanGeoModel extends GeoModel<UltramanGeoAnimatable> {
    private static final ResourceLocation MODEL =
            new ResourceLocation(UltramanMod.MODID, "geo/ultraman_hayata.geo.json");
    private static final ResourceLocation TEXTURE_BLUE =
            new ResourceLocation(UltramanMod.MODID, "textures/entity/ultraman_hayata.png");
    private static final ResourceLocation TEXTURE_RED =
            new ResourceLocation(UltramanMod.MODID, "textures/entity/ultraman_hayata_red.png");
    private static final ResourceLocation ANIMATIONS =
            new ResourceLocation(UltramanMod.MODID, "animations/ultraman_hayata.animation.json");

    @Override
    public ResourceLocation getModelResource(UltramanGeoAnimatable animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(UltramanGeoAnimatable animatable) {
        IUltramanData data = ClientUltramanState.getState(animatable.getEntityId());
        Minecraft mc = Minecraft.getInstance();
        long gameTime = mc.level != null ? mc.level.getGameTime() : 0;
        if (data.isTimerRed() && data.isTimerBlinkVisible(gameTime)) {
            return TEXTURE_RED;
        }
        return TEXTURE_BLUE;
    }

    @Override
    public ResourceLocation getAnimationResource(UltramanGeoAnimatable animatable) {
        return ANIMATIONS;
    }
}
