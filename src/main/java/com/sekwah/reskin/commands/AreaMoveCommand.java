package com.sekwah.reskin.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import com.sekwah.reskin.area.AreaManager;
import com.sekwah.reskin.area.AreaMover;

import java.util.List;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class AreaMoveCommand {

    private static final SuggestionProvider<CommandSourceStack> AREA_SUGGESTIONS = (context, builder) -> {
        List<Integer> areaIds = AreaManager.getInstance().getAreaIds();
        for (Integer id : areaIds) {
            builder.suggest(String.valueOf(id));
        }
        return builder.buildFuture();
    };

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> areaMove = literal("area_move")
                .requires(sender -> sender.hasPermission(2))
                .then(argument("area_id", IntegerArgumentType.integer(1))
                        .suggests(AREA_SUGGESTIONS)
                        .then(argument("blocks", IntegerArgumentType.integer(1, 100))
                                .then(literal("up")
                                        .executes(ctx -> {
                                            int areaId = IntegerArgumentType.getInteger(ctx, "area_id");
                                            int blocks = IntegerArgumentType.getInteger(ctx, "blocks");
                                            return execute(ctx.getSource(), areaId, blocks, true);
                                        }))
                                .then(literal("down")
                                        .executes(ctx -> {
                                            int areaId = IntegerArgumentType.getInteger(ctx, "area_id");
                                            int blocks = IntegerArgumentType.getInteger(ctx, "blocks");
                                            return execute(ctx.getSource(), areaId, blocks, false);
                                        }))));

        dispatcher.register(areaMove);
    }

    private static int execute(CommandSourceStack source, int areaId, int blocks, boolean up) {
        AreaManager areaManager = AreaManager.getInstance();
        AreaManager.Area area = areaManager.getArea(areaId);
        
        if (area == null) {
            source.sendFailure(Component.literal("Area " + areaId + " not found!").withStyle(ChatFormatting.RED));
            return -1;
        }
        
        // Check bounds
        int newMinY = area.getMinPos().getY() + (up ? blocks : -blocks);
        int newMaxY = area.getMaxPos().getY() + (up ? blocks : -blocks);
        
        if (newMinY < -64 || newMaxY > 320) {
            source.sendFailure(Component.literal("Movement would go out of world bounds!").withStyle(ChatFormatting.RED));
            return -1;
        }
        
        // Start movement
        AreaMover mover = new AreaMover(area, blocks, up);
        mover.startMoving();
        
        String direction = up ? "up" : "down";
        source.sendSuccess(() -> Component.literal("Moving area " + areaId + " " + blocks + " blocks " + direction + "...").withStyle(ChatFormatting.GREEN), false);
        
        return 1;
    }
}