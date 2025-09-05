package com.sekwah.reskin.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.sekwah.reskin.mocap.MocapSystem;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class WCloneRecordStopCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("wclone_record_stop")
            .executes(ctx -> {
                try {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    
                    // Проверяем, записывается ли игрок
                    if (!com.sekwah.reskin.mocap.MocapSystem.isRecording(player.getUUID())) {
                        ctx.getSource().sendFailure(Component.literal("Вы не записываете движения."));
                        return 0;
                    }
                    
                    // Останавливаем запись
                    boolean success = com.sekwah.reskin.mocap.MocapSystem.stopRecording(player);
                    
                    if (!success) {
                        ctx.getSource().sendFailure(Component.literal("Не удалось остановить запись."));
                    }
                    
                    return Command.SINGLE_SUCCESS;
                } catch (Exception e) {
                    e.printStackTrace();
                    ctx.getSource().sendFailure(Component.literal("Ошибка: " + e.getMessage()));
                    return 0;
                }
            })
        );
    }
} 