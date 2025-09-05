package com.sekwah.reskin.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.Minecraft;
import com.sekwah.reskin.client.event.GhostModeHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public class GhostRenderMixin {
    
    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderHead(AbstractClientPlayer player, float entityYaw, float partialTicks, 
                             PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        // Проверяем, является ли это локальный игрок и он в режиме призрака
        Minecraft minecraft = Minecraft.getInstance();
        boolean isLocalPlayer = minecraft.player != null && player.equals(minecraft.player);
        boolean isGhost = GhostModeHandler.isInGhostMode();
        
        if (isLocalPlayer && isGhost) {
            // Устанавливаем прозрачность для локального призрака
            poseStack.pushPose();
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.5F); // 50% прозрачность
        }
    }
    
    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderTail(AbstractClientPlayer player, float entityYaw, float partialTicks, 
                             PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        // Проверяем, является ли это локальный игрок и он в режиме призрака
        Minecraft minecraft = Minecraft.getInstance();
        boolean isLocalPlayer = minecraft.player != null && player.equals(minecraft.player);
        boolean isGhost = GhostModeHandler.isInGhostMode();
        
        if (isLocalPlayer && isGhost) {
            // Восстанавливаем состояние
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            poseStack.popPose();
        }
    }
} 