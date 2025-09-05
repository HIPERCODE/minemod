package com.sekwah.reskin.mixin;

import net.minecraft.client.player.LocalPlayer;
import com.sekwah.reskin.client.event.GhostModeHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class GhostMovementMixin {
    
    // Отключаем возможность летать сквозь блоки
    @Inject(method = "isNoPhysics", at = @At("HEAD"), cancellable = true)
    private void onIsNoPhysics(CallbackInfoReturnable<Boolean> cir) {
        if (GhostModeHandler.isInGhostMode()) {
            cir.setReturnValue(false);
        }
    }
    
    // Отключаем возможность проходить сквозь блоки
    @Inject(method = "canPassThrough", at = @At("HEAD"), cancellable = true)
    private void onCanPassThrough(CallbackInfoReturnable<Boolean> cir) {
        if (GhostModeHandler.isInGhostMode()) {
            cir.setReturnValue(false);
        }
    }
} 