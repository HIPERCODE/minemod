package com.sekwah.reskin.items;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

public class SelectionWandItem extends Item {
    
    public SelectionWandItem(Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        
        if (!level.isClientSide) {
            // Получаем позицию, на которую смотрит игрок
            BlockPos targetPos = player.blockPosition();
            
            // Используем raycast для получения точной позиции
            net.minecraft.world.phys.BlockHitResult hitResult = level.clip(
                new net.minecraft.world.level.ClipContext(
                    player.getEyePosition(),
                    player.getEyePosition().add(player.getLookAngle().scale(5.0)),
                    net.minecraft.world.level.ClipContext.Block.OUTLINE,
                    net.minecraft.world.level.ClipContext.Fluid.NONE,
                    player
                )
            );
            
            if (hitResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                targetPos = hitResult.getBlockPos();
            }
            
            // Получаем NBT данные предмета
            CompoundTag nbt = itemstack.getOrCreateTag();
            
            if (!nbt.contains("firstPosX")) {
                // Первая точка
                nbt.putInt("firstPosX", targetPos.getX());
                nbt.putInt("firstPosY", targetPos.getY());
                nbt.putInt("firstPosZ", targetPos.getZ());
                player.sendSystemMessage(Component.literal("§aПервая точка установлена: " + targetPos.getX() + ", " + targetPos.getY() + ", " + targetPos.getZ()));
                player.sendSystemMessage(Component.literal("§eТеперь посмотрите на вторую точку и кликните снова"));
            } else {
                // Вторая точка
                int firstX = nbt.getInt("firstPosX");
                int firstY = nbt.getInt("firstPosY");
                int firstZ = nbt.getInt("firstPosZ");
                
                int secondX = targetPos.getX();
                int secondY = targetPos.getY();
                int secondZ = targetPos.getZ();
                
                // Вычисляем границы области
                int minX = Math.min(firstX, secondX);
                int maxX = Math.max(firstX, secondX);
                int minY = Math.min(firstY, secondY);
                int maxY = Math.max(firstY, secondY);
                int minZ = Math.min(firstZ, secondZ);
                int maxZ = Math.max(firstZ, secondZ);
                
                player.sendSystemMessage(Component.literal("§aВторая точка установлена: " + secondX + ", " + secondY + ", " + secondZ));
                player.sendSystemMessage(Component.literal("§eОбласть выделена: " + (maxX - minX + 1) + "x" + (maxY - minY + 1) + "x" + (maxZ - minZ + 1)));
                
                // Выполняем превращение
                transformIntoArea(level, player, minX, maxX, minY, maxY, minZ, maxZ);
                
                // Удаляем предмет
                if (!player.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
            }
        }
        
        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }
    
    private void transformIntoArea(Level level, Player player, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        // Здесь будет логика превращения в область
        // Пока просто отправляем сообщение
        player.sendSystemMessage(Component.literal("§6Превращаюсь в область..."));
        
        // TODO: Реализовать превращение в область
        // 1. Сохранить все блоки в области
        // 2. Превратить игрока в невидимую сущность
        // 3. Создать коллизию для области
    }
    
    @Override
    public Component getName(ItemStack stack) {
        return Component.literal("Выделение");
    }
    
    // Метод для сброса выделения (можно вызвать через команду)
    public static void resetSelection(ItemStack stack) {
        CompoundTag nbt = stack.getOrCreateTag();
        nbt.remove("firstPosX");
        nbt.remove("firstPosY");
        nbt.remove("firstPosZ");
    }
} 