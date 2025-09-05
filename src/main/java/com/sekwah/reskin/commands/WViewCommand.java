package com.sekwah.reskin.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import com.sekwah.reskin.network.protocol.ViewCameraPacket;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class WViewCommand {

    // Храним информацию о том, кто на кого смотрит
    private static final Map<UUID, ViewData> activeViews = new HashMap<>();

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> wview = literal("wview")
                .requires(sender -> sender.hasPermission(2)) // Требует OP права
                .then(argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                            return execute(ctx.getSource(), target);
                        }));

        dispatcher.register(wview);
    }

    private static int execute(CommandSourceStack source, ServerPlayer target) {
        try {
            ServerPlayer sender = source.getPlayer();
            if (sender == null) {
                MutableComponent errorMessage = Component.translatable("wview.error.no_player");
                Style redMessage = errorMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
                source.sendFailure(errorMessage.setStyle(redMessage));
                return -1;
            }

            UUID targetUUID = target.getUUID();
            UUID senderUUID = sender.getUUID();

            // Проверяем, есть ли уже активный просмотр
            ViewData existingView = activeViews.get(targetUUID);
            
            if (existingView != null && existingView.viewerUUID.equals(senderUUID)) {
                // Отключаем просмотр
                activeViews.remove(targetUUID);
                
                // Отправляем пакет для возврата в нормальное состояние
                ViewCameraPacket packet = new ViewCameraPacket(targetUUID, false, Vec3.ZERO, 0, 0);
                com.sekwah.reskin.network.PacketHandler.sendToPlayer(packet, target);
                
                MutableComponent successMessage = Component.translatable(
                    "wview.disabled", 
                    target.getScoreboardName()
                );
                Style greenMessage = successMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN));
                source.sendSuccess(() -> successMessage.setStyle(greenMessage), false);

                // Не отправляем сообщение целевому игроку при отключении просмотра
                
                         } else {
                 // Включаем просмотр
                 Vec3 senderPos = sender.position();
                 float senderYaw = sender.getYRot();
                 float senderPitch = sender.getXRot();
                 
                 ViewData viewData = new ViewData(senderUUID, senderPos, senderYaw, senderPitch);
                 activeViews.put(targetUUID, viewData);
                 
                 // Отправляем пакет для переноса камеры
                 // targetUUID - это UUID игрока, чья камера будет перенесена
                 ViewCameraPacket packet = new ViewCameraPacket(targetUUID, true, senderPos, senderYaw, senderPitch);
                 com.sekwah.reskin.network.PacketHandler.sendToPlayer(packet, target);
                
                MutableComponent successMessage = Component.translatable(
                    "wview.enabled", 
                    target.getScoreboardName(),
                    sender.getScoreboardName()
                );
                Style greenMessage = successMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN));
                source.sendSuccess(() -> successMessage.setStyle(greenMessage), false);

                // Не отправляем сообщение целевому игроку при включении просмотра
            }
            
            return Command.SINGLE_SUCCESS;
            
        } catch (Exception e) {
            MutableComponent errorMessage = Component.translatable("wview.error");
            Style redMessage = errorMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
            source.sendFailure(errorMessage.setStyle(redMessage));
            return -1;
        }
    }

    // Метод для проверки, находится ли игрок в режиме просмотра
    public static boolean isPlayerInViewMode(UUID playerUUID) {
        return activeViews.containsKey(playerUUID);
    }

    // Метод для получения данных просмотра
    public static ViewData getViewData(UUID playerUUID) {
        return activeViews.get(playerUUID);
    }

    // Класс для хранения данных о просмотре
    public static class ViewData {
        public final UUID viewerUUID;
        public final Vec3 position;
        public final float yaw;
        public final float pitch;

        public ViewData(UUID viewerUUID, Vec3 position, float yaw, float pitch) {
            this.viewerUUID = viewerUUID;
            this.position = position;
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }
} 