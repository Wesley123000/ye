package com.hayata.ultraman.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

public class UltramanGeoRenderer extends GeoObjectRenderer<UltramanGeoAnimatable> {
    public UltramanGeoRenderer() {
        super(new UltramanGeoModel());
    }

    public void renderForPlayer(Player player, UltramanGeoAnimatable animatable, float partialTick,
                                PoseStack poseStack, MultiBufferSource buffers, int packedLight, boolean giant) {
        poseStack.pushPose();
        float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        float scale = giant ? 4.0F : 1.0F;
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        RenderType rt = RenderType.entityCutoutNoCull(getTextureLocation(animatable));
        render(poseStack, animatable, buffers, rt, buffers.getBuffer(rt), packedLight);
        poseStack.popPose();
    }
}
