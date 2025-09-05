package com.sekwah.reskin.mixin;

import net.minecraft.client.player.LocalPlayer;
import com.sekwah.reskin.client.event.GhostModeHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class SpectatorMixin {
    
    // Убираем все проблемные методы, оставляем только рендеринг
    // Ограничения будут работать через серверную логику и GameType
} 