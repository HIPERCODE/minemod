package com.sekwah.reskin.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.phys.AABB;

import java.util.Collection;
import java.util.List;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class WAggressiveCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> waggressive = literal("waggressive")
                .requires(sender -> sender.hasPermission(2))
                .then(argument("radius", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 100))
                        .then(argument("target", EntityArgument.player())
                                .executes(ctx -> {
                                    int radius = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "radius");
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                    return execute(ctx.getSource(), radius, target);
                                })));

        dispatcher.register(waggressive);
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
                 if (canMobTargetPlayer(mob, target)) {
                     mob.setTarget(target);
                     mob.setAggressive(true);

                     mob.setNoAi(false);

                     if (mob.getNavigation() != null) {
                         mob.getNavigation().moveTo(target, 1.0);
                     }

                     if (mob instanceof net.minecraft.world.entity.animal.Wolf wolf) {
                         if (wolf.isTame()) {
                             wolf.setTarget(target);
                             wolf.setAggressive(true);
                             wolf.setTame(false);
                         } else if (wolf.isAngry()) {
                             wolf.setTarget(target);
                             wolf.setAggressive(true);
                         }
                     }

                     mob.goalSelector.tick();
                     mob.targetSelector.tick();
                     
                     affectedMobs++;
                 }
             }
            
            return Command.SINGLE_SUCCESS;
            
        } catch (Exception e) {
            return -1;
        }
    }
    
    private static boolean canMobTargetPlayer(Mob mob, ServerPlayer player) {
        if (!mob.isAlive() || mob.isDeadOrDying()) {
            return false;
        }

        double distance = mob.distanceToSqr(player);
        if (distance > 1024) {
            return false;
        }

        if (mob.isNoAi()) {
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

        if (mob instanceof net.minecraft.world.entity.animal.Wolf wolf) {
            if (wolf.isTame() && wolf.getOwner() == player) {
                return false;
            }
            if (wolf.isAngry()) {
                return true;
            }
        }

        if (mob instanceof net.minecraft.world.entity.animal.Cat cat) {
            if (cat.isTame() && cat.getOwner() == player) {
                return false;
            }
        }

        if (mob instanceof net.minecraft.world.entity.animal.horse.AbstractHorse horse) {
            if (horse.getOwnerUUID() != null && horse.getOwnerUUID().equals(player.getUUID())) {
                return false;
            }
        }
        
        return true;
    }
} 