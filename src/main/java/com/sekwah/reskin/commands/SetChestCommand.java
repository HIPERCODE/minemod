package com.sekwah.reskin.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import com.sekwah.reskin.core.EntityClone;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class SetChestCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> setChest = literal("setchest")
                .requires(sender -> sender.hasPermission(2)) // Требует OP права
                .then(argument("target", EntityArgument.entity())
                        .then(argument("pos", BlockPosArgument.blockPos())
                                .executes(ctx -> {
                                    Entity target = EntityArgument.getEntity(ctx, "target");
                                    BlockPos pos = BlockPosArgument.getBlockPos(ctx, "pos");
                                    return execute(ctx.getSource(), target, pos);
                                })));

        dispatcher.register(setChest);
    }

    private static int execute(CommandSourceStack source, Entity target, BlockPos pos) {
        if (target instanceof EntityClone clone) {
            if (clone.getJob() == EntityClone.CloneJob.FARMER) {
                clone.setFarmerChestPos(pos);
                
                MutableComponent successMessage = Component.literal("§aСундук установлен для фермера " + clone.getCloneName() + " в позиции " + pos);
                Style greenMessage = successMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN));
                source.sendSuccess(() -> successMessage.setStyle(greenMessage), false);
                
                return Command.SINGLE_SUCCESS;
            } else if (clone.getJob() == EntityClone.CloneJob.MINER) {
                clone.setMinerChestPos(pos);
                
                MutableComponent successMessage = Component.literal("§aСундук установлен для шахтера " + clone.getCloneName() + " в позиции " + pos);
                Style greenMessage = successMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN));
                source.sendSuccess(() -> successMessage.setStyle(greenMessage), false);
                
                return Command.SINGLE_SUCCESS;
            } else {
                MutableComponent errorMessage = Component.literal("§cКлон не является фермером или шахтером!");
                Style redMessage = errorMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
                source.sendFailure(errorMessage.setStyle(redMessage));
                return -1;
            }
        } else {
            MutableComponent errorMessage = Component.literal("§cЦель не является клоном!");
            Style redMessage = errorMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
            source.sendFailure(errorMessage.setStyle(redMessage));
            return -1;
        }
    }
} 