package com.sekwah.reskin.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sekwah.reskin.core.EntityClone;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class GuiEvents {

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;

        HitResult hitResult = mc.hitResult;
        if (hitResult != null && hitResult.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHitResult = (EntityHitResult) hitResult;
            Entity target = entityHitResult.getEntity();

            if (target instanceof EntityClone clone && clone.getJob() != EntityClone.CloneJob.NONE) {
                clone.getBossUUID().ifPresent(bossUUID -> {
                    if (player.getUUID().equals(bossUUID)) {
                        drawInteractionText(event.getPoseStack(), Component.translatable("gui.reskin.interact_prompt"));
                    }
                });
            }
        }
    }

    private static void drawInteractionText(PoseStack poseStack, Component text) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int stringWidth = font.width(text);
        int x = (screenWidth - stringWidth) / 2;
        int y = screenHeight / 2 + 15;

        font.drawInBatch(text, x, y, 0xFFFFFF, true, poseStack.last().pose(), mc.renderBuffers().bufferSource(), Font.DisplayMode.NORMAL, 0, 15728880);
    }
} 