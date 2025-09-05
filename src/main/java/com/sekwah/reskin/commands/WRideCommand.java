package com.sekwah.reskin.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.sekwah.reskin.items.ModItems;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class WRideCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("wride")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayer();
                    if (player != null) {
                        giveSelectionWand(player);
                        return 1;
                    }
                    return 0;
                })
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> {
                            ServerPlayer targetPlayer = EntityArgument.getPlayer(context, "player");
                            giveSelectionWand(targetPlayer);
                            context.getSource().sendSuccess(() -> Component.literal("§aПредмет 'Выделение' выдан игроку " + targetPlayer.getName().getString()), true);
                            return 1;
                        }))
        );
        
        // Команда для сброса выделения
        dispatcher.register(Commands.literal("wride_reset")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayer();
                    if (player != null) {
                        resetSelection(player);
                        return 1;
                    }
                    return 0;
                })
        );
    }
    
    private static void giveSelectionWand(ServerPlayer player) {
        ItemStack selectionWand = new ItemStack(ModItems.SELECTION_WAND.get());
        player.addItem(selectionWand);
        player.sendSystemMessage(Component.literal("§aВы получили предмет 'Выделение'!"));
        player.sendSystemMessage(Component.literal("§eИспользуйте его для выделения области и превращения в неё."));
        player.sendSystemMessage(Component.literal("§7Инструкция:"));
        player.sendSystemMessage(Component.literal("§7- Посмотрите на первую точку и кликните ПКМ"));
        player.sendSystemMessage(Component.literal("§7- Посмотрите на вторую точку и кликните ПКМ"));
        player.sendSystemMessage(Component.literal("§7- Используйте /wride_reset для сброса выделения"));
    }
    
    private static void resetSelection(ServerPlayer player) {
        // Ищем предмет "Выделение" в инвентаре игрока
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() == ModItems.SELECTION_WAND.get()) {
                com.sekwah.reskin.items.SelectionWandItem.resetSelection(stack);
                player.sendSystemMessage(Component.literal("§aВыделение сброшено!"));
                return;
            }
        }
        player.sendSystemMessage(Component.literal("§cПредмет 'Выделение' не найден в инвентаре!"));
    }
} 