package com.hayata.ultraman.client.render;

import com.hayata.ultraman.UltramanMod;
import com.hayata.ultraman.entity.UltraBarrierEntity;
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

public class UltraBarrierRenderer extends EntityRenderer<UltraBarrierEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(UltramanMod.MODID, "textures/entity/ultra_barrier.png");

    public UltraBarrierRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(UltraBarrierEntity entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        pose.pushPose();
        pose.translate(0, 1.5, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
        pose.scale(3.2F, 3.0F, 1.0F);
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        Matrix4f m = pose.last().pose();
        vc.vertex(m, -0.5F, -0.5F, 0).color(255, 255, 255, 210).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 0, 1).endVertex();
        vc.vertex(m, 0.5F, -0.5F, 0).color(255, 255, 255, 210).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 0, 1).endVertex();
        vc.vertex(m, 0.5F, 0.5F, 0).color(255, 255, 255, 210).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 0, 1).endVertex();
        vc.vertex(m, -0.5F, 0.5F, 0).color(255, 255, 255, 210).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 0, 1).endVertex();
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(UltraBarrierEntity entity) {
        return TEXTURE;
    }
}
