package com.sekwah.reskin.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.phys.AABB;

import java.util.List;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class WKillCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> wkill = literal("wkill")
                .requires(sender -> sender.hasPermission(2)) // Требует OP права
                .then(argument("radius", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 100))
                        .then(argument("target", EntityArgument.player())
                                .executes(ctx -> {
                                    int radius = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "radius");
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                    return execute(ctx.getSource(), radius, target);
                                })));

        dispatcher.register(wkill);
    }

    private static int execute(CommandSourceStack source, int radius, ServerPlayer target) {
        try {
            ServerLevel level = source.getLevel();
            BlockPos targetPos = target.blockPosition();

            AABB searchArea = new AABB(
                targetPos.getX() - radius, 
                targetPos.getY() - radius, 
                targetPos.getZ() - radius,
                targetPos.getX() + radius, 
                targetPos.getY() + radius, 
                targetPos.getZ() + radius
            );

            List<Mob> mobsInRadius = level.getEntitiesOfClass(Mob.class, searchArea);
            
            int affectedMobs = 0;
            
            for (Mob mob : mobsInRadius) {
                if (canForceKill(mob, target)) {
                    mob.setNoAi(false);

                    mob.setTarget(target);
                    mob.setAggressive(true);

                     mob.goalSelector.removeAllGoals(goal -> true);
                     mob.targetSelector.removeAllGoals(goal -> true);

                     mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(mob, ServerPlayer.class, true));

                     if (mob instanceof net.minecraft.world.entity.PathfinderMob pathfinderMob) {
                         mob.goalSelector.addGoal(1, new MeleeAttackGoal(pathfinderMob, 1.0, true));
                     }

                    if (mob.getNavigation() != null) {
                        mob.getNavigation().moveTo(target, 1.2);
                    }

                    if (mob instanceof net.minecraft.world.entity.animal.Wolf wolf) {
                        if (wolf.isTame()) {
                            wolf.setTame(false);
                        }
                        wolf.setTarget(target);
                        wolf.setAggressive(true);
                    }

                    mob.goalSelector.tick();
                    mob.targetSelector.tick();
                    
                    affectedMobs++;
                }
            }

            MutableComponent successMessage = Component.translatable(
                "wkill.success", 
                affectedMobs, 
                radius, 
                target.getScoreboardName()
            );
            Style redMessage = successMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
            source.sendSuccess(() -> successMessage.setStyle(redMessage), false);

            MutableComponent targetMessage = Component.translatable(
                "wkill.target_notification", 
                affectedMobs, 
                radius
            );
            Style redTargetMessage = targetMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
            target.sendSystemMessage(targetMessage.setStyle(redTargetMessage));
            
            return Command.SINGLE_SUCCESS;
            
        } catch (Exception e) {
            MutableComponent errorMessage = Component.translatable("wkill.error");
            Style redMessage = errorMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
            source.sendFailure(errorMessage.setStyle(redMessage));
            return -1;
        }
    }
    
    private static boolean canForceKill(Mob mob, ServerPlayer player) {
        if (!mob.isAlive() || mob.isDeadOrDying()) {
            return false;
        }

        double distance = mob.distanceToSqr(player);
        if (distance > 1024) {
            return false;
        }

        if (mob.isSleeping()) {
            return false;
        }

        if (mob.isPassenger()) {
            return false;
        }

        if (mob.isInLava()) {
            return false;
        }

        if (mob.isInWater() && !mob.canBreatheUnderwater()) {
            return false;
        }

        if (mob.isFullyFrozen()) {
            return false;
        }
        
        return true;
    }
} 