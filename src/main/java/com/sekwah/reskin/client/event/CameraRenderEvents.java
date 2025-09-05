package com.sekwah.reskin.client.event;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = "reskin")
public class CameraRenderEvents {
    
    @SubscribeEvent
    public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
        if (ViewCameraHandler.isInViewMode()) {
            Vec3 viewPos = ViewCameraHandler.getViewPosition();
            float viewYaw = ViewCameraHandler.getViewYaw();
            float viewPitch = ViewCameraHandler.getViewPitch();
            
            if (viewPos != null) {
                event.setYaw(viewYaw);
                event.setPitch(viewPitch);
            }
        }
    }
} 