package com.sekwah.reskin.core;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class MobTargetHandler {
    @SubscribeEvent
    public static void onMobTargetChange(LivingChangeTargetEvent event) {
        if (event.getNewTarget() instanceof EntityClone clone && clone.isInvisibleForMobs()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMobSpawn(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Mob mob) {
            mob.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                mob,
                EntityClone.class,
                10,
                true,
                false,
                clone -> ((EntityClone) clone).isInvisibleForMobs()
            ));
        }
    }

    @SubscribeEvent
    public static void onMobTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            for (Mob mob : event.level.getEntitiesOfClass(Mob.class, event.level.getWorldBorder().getCollisionShape().bounds())) {
                LivingEntity currentTarget = mob.getTarget();
                if (currentTarget == null || !(currentTarget instanceof EntityClone)) {
                    EntityClone nearest = mob.level().getNearestEntity(
                        mob.level().getEntitiesOfClass(EntityClone.class, mob.getBoundingBox().inflate(16), c -> c.isInvisibleForMobs()),
                        TargetingConditions.forCombat(),
                        mob,
                        mob.getX(), mob.getEyeY(), mob.getZ()
                    );
                    if (nearest != null) {
                        mob.setTarget(nearest);
                    }
                }
            }
        }
    }
} 