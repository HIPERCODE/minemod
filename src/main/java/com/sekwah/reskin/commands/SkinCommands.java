package com.sekwah.reskin.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;

public class SkinCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        SetSkinCommand.register(dispatcher);
        SetModelCommand.register(dispatcher);
        ModelObjCommand.register(dispatcher);
        ClearSkinCacheCommand.register(dispatcher);
        ClearSkinCommand.register(dispatcher);
        // Регистрируем команды клонов
        WCloneCommand.register(dispatcher);
        WCloneSleepCommand.register(dispatcher);
        
        // Регистрируем команды записи движений
                            WCloneRecordSaveCommand.register(dispatcher);
                    WCloneRecordStopCommand.register(dispatcher);
                    WCloneRecordStartCommand.register(dispatcher);
                    WCloneRecordSpeedCommand.register(dispatcher);
                    WCloneRecordStopPlaybackCommand.register(dispatcher);
        
        // Регистрируем команду агрессивности мобов
        WAggressiveCommand.register(dispatcher);
        
        // Регистрируем тестовую команду
        TestChestCommand.register(dispatcher);
        
        // Регистрируем команду установки сундука
        SetChestCommand.register(dispatcher);
        
        // Регистрируем команду принудительной агрессивности
        WForceAggressiveCommand.register(dispatcher);
        
        // Регистрируем команду тестирования волков
        TestWolfCommand.register(dispatcher);
        
        // Регистрируем команду принудительного убийства
        WKillCommand.register(dispatcher);
        
        // Регистрируем команду просмотра камеры
        WViewCommand.register(dispatcher);
        
        // Регистрируем команду режима призрака
        WGhostCommand.register(dispatcher);
        
        // Регистрируем новые команды областей
        AreaSelectCommand.register(dispatcher);
        AreaMoveCommand.register(dispatcher);
        AreaClearCommand.register(dispatcher);
    }

}
