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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

import java.util.List;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class WForceAggressiveCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> wforceaggressive = literal("wforceaggressive")
                .requires(sender -> sender.hasPermission(2)) // Требует OP права
                .then(argument("radius", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 100))
                        .then(argument("target", EntityArgument.player())
                                .executes(ctx -> {
                                    int radius = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "radius");
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                    return execute(ctx.getSource(), radius, target);
                                })));

        dispatcher.register(wforceaggressive);
    }

    private static int execute(CommandSourceStack source, int radius, ServerPlayer target) {
        try {
            ServerLevel level = source.getLevel();
            BlockPos targetPos = target.blockPosition();
            
            // Создаем область поиска мобов вокруг игрока
            AABB searchArea = new AABB(
                targetPos.getX() - radius, 
                targetPos.getY() - radius, 
                targetPos.getZ() - radius,
                targetPos.getX() + radius, 
                targetPos.getY() + radius, 
                targetPos.getZ() + radius
            );
            
            // Получаем всех мобов в радиусе
            List<Mob> mobsInRadius = level.getEntitiesOfClass(Mob.class, searchArea);
            
            int affectedMobs = 0;
            int tamedMobs = 0;
            
                         for (Mob mob : mobsInRadius) {
                 // Проверяем базовые условия
                 if (canForceMobAttack(mob, target)) {
                     // Устанавливаем игрока как цель для моба
                     mob.setTarget(target);
                     mob.setAggressive(true);
                     
                     // Принудительно включаем AI если он был отключен
                     mob.setNoAi(false);
                     
                     // Устанавливаем навигацию к цели
                     if (mob.getNavigation() != null) {
                         mob.getNavigation().moveTo(target, 1.0);
                     }
                     
                     // Специальная обработка для прирученных мобов
                     if (mob instanceof net.minecraft.world.entity.animal.Wolf wolf) {
                         if (wolf.isTame()) {
                             wolf.setTarget(target);
                             wolf.setAggressive(true);
                             // Принудительно заставляем атаковать, не снимая приручение
                             wolf.setTame(false);
                             tamedMobs++;
                         }
                     } else if (mob instanceof net.minecraft.world.entity.animal.Cat cat) {
                         if (cat.isTame()) {
                             cat.setTarget(target);
                             cat.setAggressive(true);
                             // Не можем снять приручение с кошки, но можем заставить атаковать
                             tamedMobs++;
                         }
                     }
                     
                     // Принудительно обновляем AI цели
                     mob.goalSelector.tick();
                     mob.targetSelector.tick();
                     
                     affectedMobs++;
                 }
             }
            
            // Отправляем сообщение об успехе
            MutableComponent successMessage = Component.translatable(
                "wforceaggressive.success", 
                affectedMobs, 
                radius, 
                target.getScoreboardName(),
                tamedMobs
            );
            Style greenMessage = successMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN));
            source.sendSuccess(() -> successMessage.setStyle(greenMessage), false);
            
            // Отправляем сообщение цели
            MutableComponent targetMessage = Component.translatable(
                "wforceaggressive.target_notification", 
                affectedMobs, 
                radius,
                tamedMobs
            );
            Style redMessage = targetMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
            target.sendSystemMessage(targetMessage.setStyle(redMessage));
            
            return Command.SINGLE_SUCCESS;
            
        } catch (Exception e) {
            MutableComponent errorMessage = Component.translatable("wforceaggressive.error");
            Style redMessage = errorMessage.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.RED));
            source.sendFailure(errorMessage.setStyle(redMessage));
            return -1;
        }
    }
    
    private static boolean canForceMobAttack(Mob mob, ServerPlayer player) {
        // Проверяем, что моб жив и может атаковать
        if (!mob.isAlive() || mob.isDeadOrDying()) {
            return false;
        }
        
        // Проверяем расстояние до игрока (не более 32 блоков для эффективности)
        double distance = mob.distanceToSqr(player);
        if (distance > 1024) { // 32^2 = 1024
            return false;
        }
        
        // Проверяем, что моб не находится в состоянии покоя
        if (mob.isNoAi()) {
            return false;
        }
        
        // Проверяем, что моб не находится в кровати
        if (mob.isSleeping()) {
            return false;
        }
        
        // Проверяем, что моб не находится в транспортном средстве
        if (mob.isPassenger()) {
            return false;
        }
        
        // Проверяем, что моб не находится в лаве
        if (mob.isInLava()) {
            return false;
        }
        
        // Проверяем, что моб не находится в воде (если он не может плавать)
        if (mob.isInWater() && !mob.canBreatheUnderwater()) {
            return false;
        }
        
        // Проверяем, что моб не находится в состоянии заморозки
        if (mob.isFullyFrozen()) {
            return false;
        }
        
        return true;
    }
} 