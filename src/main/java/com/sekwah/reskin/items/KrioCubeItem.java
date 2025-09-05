package com.sekwah.reskin.items;

import com.sekwah.reskin.core.KrioCubeEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class KrioCubeItem extends Item {
    
    public KrioCubeItem(Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        
        if (!level.isClientSide) {
            // Создаём сущность КриоКуба
            KrioCubeEntity krioCube = new KrioCubeEntity(level, player);
            
            // Устанавливаем позицию и направление
            Vec3 lookVec = player.getLookAngle();
            double x = player.getX();
            double y = player.getY() + player.getEyeHeight() - 0.1;
            double z = player.getZ();
            
            krioCube.setPos(x, y, z);
            krioCube.setDeltaMovement(lookVec.x * 1.5, lookVec.y * 1.5, lookVec.z * 1.5);
            
            // Добавляем сущность в мир
            level.addFreshEntity(krioCube);
            
            // Убираем предмет из руки игрока
            if (!player.getAbilities().instabuild) {
                itemstack.shrink(1);
            }
        }
        
        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }
} 