package com.sekwah.reskin.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import com.sekwah.reskin.client.event.ViewCameraHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {
    
    @Shadow private Vec3 position;
    @Shadow private float xRot;
    @Shadow private float yRot;
    
    @Inject(method = "setup", at = @At("TAIL"))
    private void onSetupCamera(CallbackInfo ci) {
        if (ViewCameraHandler.isInViewMode()) {
            // Получаем данные просмотра
            Vec3 viewPos = ViewCameraHandler.getViewPosition();
            float viewYaw = ViewCameraHandler.getViewYaw();
            float viewPitch = ViewCameraHandler.getViewPitch();
            
            if (viewPos != null) {
                // Устанавливаем позицию и поворот камеры ПОСЛЕ того, как Minecraft установил свою
                this.position = viewPos;
                this.yRot = viewYaw;
                this.xRot = viewPitch;
            }
        }
    }
} 