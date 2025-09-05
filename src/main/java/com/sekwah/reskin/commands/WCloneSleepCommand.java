package com.sekwah.reskin.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.sekwah.reskin.core.ModEntities;
import com.sekwah.reskin.core.EntityClone;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import java.util.stream.Collectors;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class WCloneSleepCommand {
    private static final SuggestionProvider<CommandSourceStack> CLONE_SUGGESTIONS = (ctx, builder) -> {
        ServerLevel world = ctx.getSource().getLevel();
        var names = world.getEntities(ModEntities.CLONE.get(), e -> e.getCustomName() != null)
            .stream()
            .map(e -> e.getCustomName().getString())
            .collect(Collectors.toSet());
        return SharedSuggestionProvider.suggest(names, builder);
    };

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("wclone_sleep")
            .then(argument("clone_name", StringArgumentType.string())
                .suggests(CLONE_SUGGESTIONS)
                .executes(ctx -> {
                    try {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        ServerLevel world = player.serverLevel();
                        String cloneName = StringArgumentType.getString(ctx, "clone_name");
                        
                        EntityClone clone = world.getEntities(ModEntities.CLONE.get(), e ->
                            e.getCustomName() != null && e.getCustomName().getString().equals(cloneName)
                        ).stream().findFirst().orElse(null);
                        
                        if (clone == null) {
                            ctx.getSource().sendFailure(Component.literal("Клон с именем '" + cloneName + "' не найден!"));
                            return 0;
                        }

                        HitResult hitResult = world.clip(new ClipContext(
                            player.getEyePosition(),
                            player.getEyePosition().add(player.getLookAngle().scale(5.0)),
                            ClipContext.Block.OUTLINE,
                            ClipContext.Fluid.NONE,
                            player
                        ));

                        if (hitResult.getType() != HitResult.Type.BLOCK) {
                            ctx.getSource().sendFailure(Component.literal("Вы должны смотреть на кровать!"));
                            return 0;
                        }

                        BlockPos hitPos = ((net.minecraft.world.phys.BlockHitResult) hitResult).getBlockPos();
                        BlockState hitState = world.getBlockState(hitPos);

                        if (!(hitState.getBlock() instanceof BedBlock)) {
                            ctx.getSource().sendFailure(Component.literal("Вы должны смотреть на кровать!"));
                            return 0;
                        }

                        // Переключаем состояние сна
                        boolean newSleepingState = !clone.isSleeping();
                        clone.setSleeping(newSleepingState);
                        
                        if (newSleepingState) {
                            // Клон засыпает
                            clone.setBedPos(hitPos);
                            ctx.getSource().sendSuccess(() -> Component.literal("Клон " + cloneName + " идет спать на кровать"), false);
                        } else {
                            // Клон просыпается
                            clone.setBedPos(null);
                            ctx.getSource().sendSuccess(() -> Component.literal("Клон " + cloneName + " проснулся"), false);
                        }

                        return Command.SINGLE_SUCCESS;
                    } catch (Exception e) {
                        return 0;
                    }
                })
            )
        );
    }
} 