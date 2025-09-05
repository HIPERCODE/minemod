package com.sekwah.reskin.mocap.events;

import com.sekwah.reskin.ReSkin;
import com.sekwah.reskin.mocap.MocapSystem;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ReSkin.MOD_ID)
public class MocapEventHandler {
    
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        MocapSystem.setServer(event.getServer());
    }
    
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            MocapSystem.onServerTick();
        }
    }
} 