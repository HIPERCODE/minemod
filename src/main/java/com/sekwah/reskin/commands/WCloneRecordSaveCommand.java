package com.sekwah.reskin.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.sekwah.reskin.core.EntityClone;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.ArrayList;

public class WCloneRecordSaveCommand {
    
    private static final SuggestionProvider<CommandSourceStack> CLONE_SUGGESTIONS = (ctx, builder) -> {
        ServerLevel world = ctx.getSource().getLevel();
        List<String> cloneNames = new ArrayList<>();
        
        for (var entity : world.getAllEntities()) {
            if (entity instanceof EntityClone clone) {
                String name = clone.getCloneName();
                if (name != null && !name.isEmpty() && !cloneNames.contains(name)) {
                    cloneNames.add(name);
                }
            }
        }
        
        return SharedSuggestionProvider.suggest(cloneNames, builder);
    };
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("wclone_record_save")
            .then(Commands.argument("clone_name", StringArgumentType.string())
                .suggests(CLONE_SUGGESTIONS)
                .executes(ctx -> {
                    try {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        String cloneName = StringArgumentType.getString(ctx, "clone_name");
                        
                                // Проверяем, не записывается ли уже этот игрок
        if (com.sekwah.reskin.mocap.MocapSystem.isRecording(player.getUUID())) {
                            ctx.getSource().sendFailure(Component.literal("Вы уже записываете движения! Сначала остановите текущую запись."));
                            return 0;
                        }
                        
                        // Проверяем, существует ли клон с таким именем
                        ServerLevel world = player.serverLevel();
                        boolean cloneExists = false;
                        for (var entity : world.getAllEntities()) {
                            if (entity instanceof EntityClone clone && cloneName.equals(clone.getCloneName())) {
                                cloneExists = true;
                                break;
                            }
                        }
                        
                        if (!cloneExists) {
                            ctx.getSource().sendFailure(Component.literal("Клон с именем '" + cloneName + "' не найден!"));
                            return 0;
                        }
                        
                                // Начинаем запись
        String recordingName = "recording_" + cloneName + "_" + System.currentTimeMillis();
        boolean success = com.sekwah.reskin.mocap.MocapSystem.startRecording(player, recordingName);
                        
                        if (success) {
                            ctx.getSource().sendSuccess(() -> Component.literal("Начата запись движений для клона '" + cloneName + "'. " +
                                "Используйте /wclone_record_stop для остановки записи."), false);
                        } else {
                            ctx.getSource().sendFailure(Component.literal("Не удалось начать запись движений."));
                        }
                        
                        return Command.SINGLE_SUCCESS;
                    } catch (Exception e) {
                        e.printStackTrace();
                        ctx.getSource().sendFailure(Component.literal("Ошибка: " + e.getMessage()));
                        return 0;
                    }
                })
            )
        );
    }
} 