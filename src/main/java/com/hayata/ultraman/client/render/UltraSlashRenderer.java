package com.hayata.ultraman.client.render;

import com.hayata.ultraman.UltramanMod;
import com.hayata.ultraman.entity.UltraSlashEntity;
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

public class UltraSlashRenderer extends EntityRenderer<UltraSlashEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(UltramanMod.MODID, "textures/entity/ultra_slash.png");

    public UltraSlashRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(UltraSlashEntity entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(entity.getSpin() + partialTick * 45.0F));
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.scale(1.5F, 1.5F, 1.5F);
        renderQuad(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE)), 0xF000F0);
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, packedLight);
    }

    private void renderQuad(PoseStack pose, VertexConsumer vc, int light) {
        Matrix4f m = pose.last().pose();
        vc.vertex(m, -0.5F, -0.5F, 0).color(255, 255, 255, 255).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();
        vc.vertex(m, 0.5F, -0.5F, 0).color(255, 255, 255, 255).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();
        vc.vertex(m, 0.5F, 0.5F, 0).color(255, 255, 255, 255).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();
        vc.vertex(m, -0.5F, 0.5F, 0).color(255, 255, 255, 255).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(UltraSlashEntity entity) {
        return TEXTURE;
    }
}
