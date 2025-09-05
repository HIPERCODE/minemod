package com.sekwah.reskin.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.sekwah.reskin.core.EntityClone;
import com.sekwah.reskin.mocap.MocapSystem;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.ArrayList;

public class WCloneRecordStopPlaybackCommand {
    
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
        dispatcher.register(Commands.literal("wclone_record_stop_playback")
            .then(Commands.argument("clone_name", StringArgumentType.string())
                .suggests(CLONE_SUGGESTIONS)
                .executes(ctx -> {
                    try {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        String cloneName = StringArgumentType.getString(ctx, "clone_name");
                        
                        ServerLevel world = player.serverLevel();
                        
                        // Находим клона
                        EntityClone targetClone = null;
                        for (var entity : world.getAllEntities()) {
                            if (entity instanceof EntityClone clone && cloneName.equals(clone.getCloneName())) {
                                targetClone = clone;
                                break;
                            }
                        }
                        
                        if (targetClone == null) {
                            ctx.getSource().sendFailure(Component.literal("Клон с именем '" + cloneName + "' не найден!"));
                            return 0;
                        }
                        
                        // Проверяем, воспроизводится ли запись
                        if (!MocapSystem.isPlaying(targetClone)) {
                            ctx.getSource().sendFailure(Component.literal("Клон не воспроизводит запись."));
                            return 0;
                        }
                        
                        // Останавливаем воспроизведение
                        MocapSystem.stopPlaying(targetClone);
                        
                        ctx.getSource().sendSuccess(() -> Component.literal(
                            "Воспроизведение записи клона '" + cloneName + "' остановлено."), false);
                        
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