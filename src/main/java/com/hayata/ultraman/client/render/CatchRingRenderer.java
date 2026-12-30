package com.hayata.ultraman.client.render;

import com.hayata.ultraman.UltramanMod;
import com.hayata.ultraman.entity.CatchRingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class CatchRingRenderer extends EntityRenderer<CatchRingEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(UltramanMod.MODID, "textures/entity/catch_ring.png");

    public CatchRingRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(CatchRingEntity entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        for (int i = 0; i < 2; i++) {
            pose.pushPose();
            pose.translate(0, i * 0.45 - 0.15, 0);
            pose.mulPose(Axis.YP.rotationDegrees((entity.tickCount + partialTick) * (i == 0 ? 18 : -18)));
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            pose.scale(1.8F, 1.8F, 1.8F);
            Matrix4f m = pose.last().pose();
            vc.vertex(m, -0.5F, -0.5F, 0).color(255, 255, 255, 240).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 0, 1).endVertex();
            vc.vertex(m, 0.5F, -0.5F, 0).color(255, 255, 255, 240).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 0, 1).endVertex();
            vc.vertex(m, 0.5F, 0.5F, 0).color(255, 255, 255, 240).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 0, 1).endVertex();
            vc.vertex(m, -0.5F, 0.5F, 0).color(255, 255, 255, 240).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 0, 1).endVertex();
            pose.popPose();
        }
        super.render(entity, yaw, partialTick, pose, buffers, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(CatchRingEntity entity) {
        return TEXTURE;
    }
}
