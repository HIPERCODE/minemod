package com.sekwah.reskin.client.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import com.sekwah.reskin.network.protocol.ViewCameraPacket;

public class ViewCameraHandler {
    
    private static boolean isInViewMode = false;
    private static float originalYaw = 0;
    private static float originalPitch = 0;
    private static Vec3 viewPosition = null;
    private static float viewYaw = 0;
    private static float viewPitch = 0;

    public static void handleViewCamera(ViewCameraPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        
        if (player == null) return;

        if (packet.isEnableView()) {
            // Включаем режим просмотра
            if (!isInViewMode) {
                // Сохраняем оригинальный поворот камеры
                originalYaw = player.getYRot();
                originalPitch = player.getXRot();
            }
            
            // Устанавливаем новую позицию камеры и поворот
            viewPosition = packet.getPosition();
            viewYaw = packet.getYaw();
            viewPitch = packet.getPitch();
            
            isInViewMode = true;
            
        } else {
            // Отключаем режим просмотра
            if (isInViewMode) {
                // Возвращаем к оригинальному повороту камеры
                player.setYRot(originalYaw);
                player.setXRot(originalPitch);
                
                // Сбрасываем состояние
                isInViewMode = false;
                originalYaw = 0;
                originalPitch = 0;
                viewPosition = null;
                viewYaw = 0;
                viewPitch = 0;
            }
        }
    }

    // Метод для обновления позиции камеры каждый тик (теперь не нужен, так как используется Mixin)
    public static void tick() {
        // Камера теперь управляется через CameraMixin
    }

    public static boolean isInViewMode() {
        return isInViewMode;
    }
    
    public static Vec3 getViewPosition() {
        return viewPosition;
    }
    
    public static float getViewYaw() {
        return viewYaw;
    }
    
    public static float getViewPitch() {
        return viewPitch;
    }
} 