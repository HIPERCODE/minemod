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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Wolf;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class TestWolfCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> testWolf = literal("testwolf")
                .requires(sender -> sender.hasPermission(2)) // Требует OP права
                .then(argument("target", EntityArgument.entity())
                        .executes(ctx -> {
                            Entity target = EntityArgument.getEntity(ctx, "target");
                            return execute(ctx.getSource(), target);
                        }));

        dispatcher.register(testWolf);
    }

    private static int execute(CommandSourceStack source, Entity target) {
        if (target instanceof Wolf wolf) {
            MutableComponent message = Component.literal("§aИнформация о волке:");
            Style greenMessage = message.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN));
            source.sendSuccess(() -> message.setStyle(greenMessage), false);
            
            source.sendSuccess(() -> Component.literal("§eID: " + wolf.getId()), false);
            source.sendSuccess(() -> Component.literal("§eПриручен: " + wolf.isTame()), false);
            source.sendSuccess(() -> Component.literal("§eАгрессивный: " + wolf.isAngry()), false);
            source.sendSuccess(() -> Component.literal("§eВладелец: " + (wolf.getOwner() != null ? wolf.getOwner().getScoreboardName() : "нет")), false);
            source.sendSuccess(() -> Component.literal("§eЦель: " + (wolf.getTarget() != null ? wolf.getTarget().getScoreboardName() : "нет")), false);
            source.sendSuccess(() -> Component.literal("§eАгрессивное состояние: " + wolf.isAggressive()), false);
            source.sendSuccess(() -> Component.literal("§eЖив: " + wolf.isAlive()), false);
            source.sendSuccess(() -> Component.literal("§eЗдоровье: " + wolf.getHealth() + "/" + wolf.getMaxHealth()), false);
            
            return Command.SINGLE_SUCCESS;
        } else {
            MutableComponent errorMessage = Component.literal("§cЦель не является волком!");
            Style redMessage = errorMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
            source.sendFailure(errorMessage.setStyle(redMessage));
            return -1;
        }
    }
} 