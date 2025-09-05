package com.sekwah.reskin.client.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = "reskin")
public class LevelRenderEvents {
    
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            if (ViewCameraHandler.isInViewMode()) {
                Minecraft minecraft = Minecraft.getInstance();
                LocalPlayer player = minecraft.player;
                
                if (player != null) {
                    Vec3 viewPos = ViewCameraHandler.getViewPosition();
                    float viewYaw = ViewCameraHandler.getViewYaw();
                    float viewPitch = ViewCameraHandler.getViewPitch();
                    
                    if (viewPos != null) {
                        // Принудительно устанавливаем позицию игрока для камеры
                        player.setPos(viewPos.x, viewPos.y, viewPos.z);
                        player.setYRot(viewYaw);
                        player.setXRot(viewPitch);
                    }
                }
            }
        }
    }
} 