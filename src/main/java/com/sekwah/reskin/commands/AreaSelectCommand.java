package com.sekwah.reskin.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static net.minecraft.commands.Commands.literal;

public class AreaSelectCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> areaSelect = literal("area_select")
                .requires(sender -> sender.hasPermission(2))
                .executes(ctx -> execute(ctx.getSource()));

        dispatcher.register(areaSelect);
    }

    private static int execute(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can use this command"));
            return -1;
        }

        // Create selection wand
        ItemStack wand = new ItemStack(Items.STICK);
        wand.setHoverName(Component.literal("Area Selection Wand").withStyle(ChatFormatting.GOLD));
        
        // Add NBT tag to identify it
        CompoundTag tag = wand.getOrCreateTag();
        tag.putBoolean("area_wand", true);
        
        // Give to player
        if (player.addItem(wand)) {
            source.sendSuccess(() -> Component.literal("Area selection wand given!").withStyle(ChatFormatting.GREEN), false);
        } else {
            source.sendFailure(Component.literal("Inventory full!"));
            return -1;
        }

        return 1;
    }
}