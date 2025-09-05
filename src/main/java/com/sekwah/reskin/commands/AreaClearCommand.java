package com.sekwah.reskin.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import com.sekwah.reskin.area.AreaManager;

import static net.minecraft.commands.Commands.literal;

public class AreaClearCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> areaClear = literal("area_clear")
                .requires(sender -> sender.hasPermission(2))
                .executes(ctx -> execute(ctx.getSource()));

        dispatcher.register(areaClear);
    }

    private static int execute(CommandSourceStack source) {
        AreaManager areaManager = AreaManager.getInstance();
        int count = areaManager.getAreaCount();
        
        areaManager.removeAllAreas();
        
        source.sendSuccess(() -> Component.literal("Cleared " + count + " areas.").withStyle(ChatFormatting.GREEN), false);
        
        return 1;
    }
}