package com.sekwah.reskin.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.sekwah.reskin.ReSkin;
import com.sekwah.reskin.items.ModItems;
import com.sekwah.reskin.modelobj.ModelObjManager;
import com.sekwah.reskin.network.PacketHandler;
import com.sekwah.reskin.network.protocol.S2CModelBytesPacket;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.stream.Stream;

public class ModelObjCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("modelobj")
            .requires(src -> src.hasPermission(2))
            .then(Commands.argument("name", StringArgumentType.word())
                .suggests((ctx, builder) -> {
                    try (Stream<Path> stream = Files.list(ModelObjManager.OBJ_DIR)) {
                        var names = stream
                                .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".obj"))
                                .map(p -> p.getFileName().toString().replaceFirst("\\.obj$", ""))
                                .toList();
                        return SharedSuggestionProvider.suggest(names, builder);
                    } catch (IOException e) {
                        return builder.buildFuture();
                    }
                })
                .then(Commands.argument("scale", FloatArgumentType.floatArg(0.01f, 4096f))
                    .executes(ctx -> {
                        var source = ctx.getSource();
                        var name = StringArgumentType.getString(ctx, "name");
                        var scale = FloatArgumentType.getFloat(ctx, "scale");

                        Path objPath = ModelObjManager.OBJ_DIR.resolve(name + ".obj");
                        if (!Files.isRegularFile(objPath)) {
                            source.sendFailure(Component.literal("Файл не найден: " + objPath));
                            return 0;
                        }

                        ServerPlayer sp = source.getPlayerOrException();

                        try {
                            byte[] bytes = Files.readAllBytes(objPath);
                            // broadcast to all players
                            sp.server.getPlayerList().getPlayers().forEach(p -> PacketHandler.sendToPlayer(new S2CModelBytesPacket(name, bytes), p));
                        } catch (IOException e) {
                            ReSkin.LOGGER.error("Failed to read OBJ {}", objPath, e);
                            source.sendFailure(Component.literal("Не удалось прочитать файл: " + e.getMessage()));
                            return 0;
                        }

                        ItemStack stack = new ItemStack(ModItems.MODEL_PROJECTOR.get());
                        CompoundTag tag = stack.getOrCreateTag();
                        CompoundTag beTag = tag.getCompound("BlockEntityTag");
                        beTag.putString("model", name);
                        beTag.putFloat("scale", scale);
                        tag.put("BlockEntityTag", beTag);

                        if (!sp.getInventory().add(stack)) {
                            sp.drop(stack, false);
                        }
                        source.sendSuccess(() -> Component.literal("Выдан блок-проектор для модели " + name), true);
                        return 1;
                    })
                )
            )
        );
    }
}

