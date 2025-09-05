package com.sekwah.reskin.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import com.sekwah.reskin.network.protocol.GhostModePacket;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class WGhostCommand {

    // Храним информацию о том, кто в режиме призрака
    private static final Map<UUID, GhostData> ghostPlayers = new HashMap<>();

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> wghost = literal("wghost")
                .requires(sender -> sender.hasPermission(2)) // Требует OP права
                .then(argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                            return execute(ctx.getSource(), target);
                        }));

        dispatcher.register(wghost);
    }

    private static int execute(CommandSourceStack source, ServerPlayer target) {
        try {
            ServerPlayer sender = source.getPlayer();
            if (sender == null) {
                MutableComponent errorMessage = Component.translatable("wghost.error.no_player");
                Style redMessage = errorMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
                source.sendFailure(errorMessage.setStyle(redMessage));
                return -1;
            }

            UUID targetUUID = target.getUUID();

            // Проверяем, есть ли уже активный режим призрака
            GhostData existingGhost = ghostPlayers.get(targetUUID);
            
            if (existingGhost != null) {
                // Отключаем режим призрака
                ghostPlayers.remove(targetUUID);
                
                // Возвращаем оригинальный режим игры
                target.setGameMode(existingGhost.originalGameMode);
                
                // Отправляем пакет для отключения режима призрака
                GhostModePacket packet = new GhostModePacket(targetUUID, false);
                com.sekwah.reskin.network.PacketHandler.sendToPlayer(packet, target);
                
                MutableComponent successMessage = Component.translatable(
                    "wghost.disabled", 
                    target.getScoreboardName()
                );
                Style greenMessage = successMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN));
                source.sendSuccess(() -> successMessage.setStyle(greenMessage), false);

                MutableComponent targetMessage = Component.translatable("wghost.disabled_target");
                Style yellowMessage = targetMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.YELLOW));
                target.sendSystemMessage(targetMessage.setStyle(yellowMessage));
                
                                 } else {
                         // Включаем режим призрака
                         GameType originalGameMode = target.gameMode.getGameModeForPlayer();
                         
                         GhostData ghostData = new GhostData(originalGameMode);
                         ghostPlayers.put(targetUUID, ghostData);
                         
                                                                          // Устанавливаем режим спектатора (чтобы тело было видно), но с ограничениями
                       target.setGameMode(GameType.SPECTATOR);
                         
                         // Отправляем пакет для включения режима призрака
                         GhostModePacket packet = new GhostModePacket(targetUUID, true);
                         com.sekwah.reskin.network.PacketHandler.sendToPlayer(packet, target);
                
                MutableComponent successMessage = Component.translatable(
                    "wghost.enabled", 
                    target.getScoreboardName()
                );
                Style greenMessage = successMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN));
                source.sendSuccess(() -> successMessage.setStyle(greenMessage), false);

                MutableComponent targetMessage = Component.translatable("wghost.enabled_target");
                Style yellowMessage = targetMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.YELLOW));
                target.sendSystemMessage(targetMessage.setStyle(yellowMessage));
            }
            
            return Command.SINGLE_SUCCESS;
            
        } catch (Exception e) {
            MutableComponent errorMessage = Component.translatable("wghost.error");
            Style redMessage = errorMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
            source.sendFailure(errorMessage.setStyle(redMessage));
            return -1;
        }
    }

    // Метод для проверки, находится ли игрок в режиме призрака
    public static boolean isPlayerInGhostMode(UUID playerUUID) {
        return ghostPlayers.containsKey(playerUUID);
    }

    // Метод для получения данных призрака
    public static GhostData getGhostData(UUID playerUUID) {
        return ghostPlayers.get(playerUUID);
    }

    // Класс для хранения данных о режиме призрака
    public static class GhostData {
        public final GameType originalGameMode;

        public GhostData(GameType originalGameMode) {
            this.originalGameMode = originalGameMode;
        }
    }
} 