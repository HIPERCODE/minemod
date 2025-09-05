package com.sekwah.reskin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sekwah.reskin.client.model.ClientModelCache;
import com.sekwah.reskin.modelobj.ModelProjectorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.RenderType;

public class ModelProjectorRenderer implements BlockEntityRenderer<ModelProjectorBlockEntity> {
    public ModelProjectorRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(ModelProjectorBlockEntity be, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var loaded = ClientModelCache.get(be.getModel());
        if (loaded == null) return;

        pose.pushPose();
        pose.translate(0.5, 0.0, 0.5);
        float s = be.getScale();
        pose.scale(s, s, s);

        VertexConsumer vc = buffers.getBuffer(RenderType.solid());
        float[] v = loaded.positions;
        for (int i = 0; i + 8 < v.length; i += 9) {
            // Draw simple colored triangles (white); normals/uvs omitted
            vc.vertex(pose.last().pose(), v[i], v[i+1], v[i+2]).color(255,255,255,255).uv2(light).endVertex();
            vc.vertex(pose.last().pose(), v[i+3], v[i+4], v[i+5]).color(255,255,255,255).uv2(light).endVertex();
            vc.vertex(pose.last().pose(), v[i+6], v[i+7], v[i+8]).color(255,255,255,255).uv2(light).endVertex();
        }
        pose.popPose();
    }
}

