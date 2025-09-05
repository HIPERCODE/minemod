package com.sekwah.reskin.mixin;

import net.minecraft.server.level.ServerPlayer;
import com.sekwah.reskin.commands.WGhostCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public class ServerSpectatorMixin {
    
    @Inject(method = "isSpectator", at = @At("HEAD"), cancellable = true)
    private void onIsSpectator(CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (WGhostCommand.isPlayerInGhostMode(player.getUUID())) {
            // Возвращаем false, чтобы отключить стандартные возможности спектатора
            cir.setReturnValue(false);
        }
    }
} 