package com.sekwah.reskin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sekwah.reskin.core.KrioCubeEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

public class KrioCubeRenderer extends EntityRenderer<KrioCubeEntity> {
    
    private static final ResourceLocation TEXTURE = new ResourceLocation("reskin", "textures/item/kriocube.png");
    
    public KrioCubeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15F;
    }
    
    @Override
    public ResourceLocation getTextureLocation(KrioCubeEntity entity) {
        return TEXTURE;
    }
    
    @Override
    public void render(KrioCubeEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, 
                      MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        
        poseStack.pushPose();
        
        // Получаем углы вращения
        float rotationX = entity.getRotationX();
        float rotationY = entity.getRotationY();
        float rotationZ = entity.getRotationZ();
        
        // Применяем вращение
        poseStack.mulPose(new Quaternionf().rotateXYZ(
            (float) Math.toRadians(rotationX),
            (float) Math.toRadians(rotationY),
            (float) Math.toRadians(rotationZ)
        ));
        
        // Рендерим как простой куб с текстурой
        net.minecraft.client.renderer.entity.ItemRenderer itemRenderer = 
            net.minecraft.client.Minecraft.getInstance().getItemRenderer();
        
        // Создаём простой куб с текстурой КриоКуба
        ItemStack itemStack = new ItemStack(com.sekwah.reskin.items.ModItems.KRIO_CUBE.get());
        itemRenderer.renderStatic(itemStack, ItemDisplayContext.GROUND, packedLight, 
                                OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), 0);
        
        poseStack.popPose();
    }
} 