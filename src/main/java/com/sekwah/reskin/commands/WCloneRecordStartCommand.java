package com.sekwah.reskin.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.sekwah.reskin.core.EntityClone;
import com.sekwah.reskin.mocap.MocapSystem;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.ArrayList;
import java.io.File;

public class WCloneRecordStartCommand {
    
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
        dispatcher.register(Commands.literal("wclone_record_start")
            .then(Commands.argument("clone_name", StringArgumentType.string())
                .suggests(CLONE_SUGGESTIONS)
                .executes(ctx -> {
                    try {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        String cloneName = StringArgumentType.getString(ctx, "clone_name");
                        
                        ServerLevel world = player.serverLevel();
                        MinecraftServer server = player.getServer();
                        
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
                        
                        // Проверяем, не воспроизводится ли уже запись для этого клона
                        if (com.sekwah.reskin.mocap.MocapSystem.isPlaying(targetClone)) {
                            ctx.getSource().sendFailure(Component.literal("Клон уже воспроизводит запись."));
                            return 0;
                        }
                        
                        // Ищем запись для этого клона
                        String foundRecording = findLatestRecordingForClone(server, cloneName);
                        if (foundRecording == null) {
                            ctx.getSource().sendFailure(Component.literal("Не найдено записей для клона '" + cloneName + "'."));
                            return 0;
                        }
                        
                        ctx.getSource().sendSuccess(() -> Component.literal("Найдена запись: " + foundRecording), false);
                        
                        // Начинаем воспроизведение
                        boolean success = com.sekwah.reskin.mocap.MocapSystem.startPlaying(targetClone, foundRecording);
                        
                        if (success) {
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                "Клон '" + cloneName + "' начал воспроизведение записи."), false);
                        } else {
                            ctx.getSource().sendFailure(Component.literal("Не удалось начать воспроизведение записи."));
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
    
    private static String findLatestRecordingForClone(MinecraftServer server, String cloneName) {
        try {
            File recordingsDir = new File(server.getServerDirectory(), "recordings");
            System.out.println("Ищем записи в папке: " + recordingsDir.getAbsolutePath());
            if (!recordingsDir.exists()) {
                System.out.println("Папка recordings не существует!");
                return null;
            }
            
            String prefix = "recording_" + cloneName + "_";
            String latestRecording = null;
            long latestTimestamp = 0;
            
            System.out.println("Ищем файлы с префиксом: " + prefix);
            
            File[] files = recordingsDir.listFiles();
            if (files != null) {
                System.out.println("Найдено файлов в папке: " + files.length);
                for (File file : files) {
                    System.out.println("Проверяем файл: " + file.getName());
                    if (file.isFile() && file.getName().endsWith(".mocap")) {
                        String fileName = file.getName().substring(0, file.getName().length() - 6); // убираем .mocap
                        System.out.println("Файл .mocap: " + fileName);
                        if (fileName.startsWith(prefix)) {
                            System.out.println("Найден подходящий файл: " + fileName);
                            // Извлекаем timestamp из имени файла
                            String timestampStr = fileName.substring(prefix.length());
                            try {
                                long timestamp = Long.parseLong(timestampStr);
                                System.out.println("Timestamp: " + timestamp);
                                if (timestamp > latestTimestamp) {
                                    latestTimestamp = timestamp;
                                    latestRecording = fileName;
                                    System.out.println("Новая последняя запись: " + fileName);
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("Неправильный формат timestamp: " + timestampStr);
                                // Пропускаем файлы с неправильным форматом timestamp
                            }
                        }
                    }
                }
            }
            
            System.out.println("Итоговая найденная запись: " + latestRecording);
            return latestRecording;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
} 