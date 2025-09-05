package com.sekwah.reskin.client.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import com.sekwah.reskin.network.protocol.GhostModePacket;

public class GhostModeHandler {
    
    private static boolean isInGhostMode = false;

    public static void handleGhostMode(GhostModePacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        
        if (player == null) return;

        if (packet.isEnableGhostMode()) {
            // Включаем режим призрака
            isInGhostMode = true;
            
        } else {
            // Отключаем режим призрака
            isInGhostMode = false;
        }
    }

    public static boolean isInGhostMode() {
        return isInGhostMode;
    }
} 