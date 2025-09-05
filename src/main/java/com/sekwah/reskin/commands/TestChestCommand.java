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
import com.sekwah.reskin.core.EntityClone;
import net.minecraft.core.BlockPos;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class TestChestCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> testChest = literal("testchest")
                .requires(sender -> sender.hasPermission(2)) // Требует OP права
                .then(argument("target", EntityArgument.entity())
                        .executes(ctx -> {
                            Entity target = EntityArgument.getEntity(ctx, "target");
                            return execute(ctx.getSource(), target);
                        }));

        dispatcher.register(testChest);
    }

    private static int execute(CommandSourceStack source, Entity target) {
        if (target instanceof EntityClone clone) {
            MutableComponent message = Component.literal("§aИнформация о клоне:");
            Style greenMessage = message.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN));
            source.sendSuccess(() -> message.setStyle(greenMessage), false);
            
            source.sendSuccess(() -> Component.literal("§eID: " + clone.getId()), false);
            source.sendSuccess(() -> Component.literal("§eИмя: " + clone.getCloneName()), false);
            source.sendSuccess(() -> Component.literal("§eПрофессия: " + clone.getJob()), false);
            source.sendSuccess(() -> Component.literal("§eРабота активна: " + clone.isJobActive()), false);
            
            if (clone.getJob() == EntityClone.CloneJob.FARMER) {
                source.sendSuccess(() -> Component.literal("§eРадиус сбора: " + clone.getFarmer_HarvestRadius()), false);
                source.sendSuccess(() -> Component.literal("§eСкладировать в сундук: " + clone.getFarmer_ShouldDeposit()), false);
                source.sendSuccess(() -> Component.literal("§eПересаживать урожай: " + clone.getFarmer_ShouldReplant()), false);
                
                BlockPos chestPos = clone.getFarmerChestPos();
                if (chestPos != null) {
                    source.sendSuccess(() -> Component.literal("§aСундук установлен: " + chestPos), false);
                } else {
                    source.sendSuccess(() -> Component.literal("§cСундук не установлен"), false);
                }
            }
            
            return Command.SINGLE_SUCCESS;
        } else {
            MutableComponent errorMessage = Component.literal("§cЦель не является клоном!");
            Style redMessage = errorMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
            source.sendFailure(errorMessage.setStyle(redMessage));
            return -1;
        }
    }
} 