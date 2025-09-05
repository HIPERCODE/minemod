package com.sekwah.reskin.mixin;

import com.sekwah.reskin.core.EntityClone;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;

@Mixin(MeleeAttackGoal.class)
public class MeleeAttackGoalMixin {
    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void reskin$allowCloneAttack(CallbackInfoReturnable<Boolean> cir) {
        MeleeAttackGoal self = (MeleeAttackGoal) (Object) this;
        try {
            Field mobField = self.getClass().getSuperclass().getDeclaredField("mob");
            mobField.setAccessible(true);
            Mob mob = (Mob) mobField.get(self);
            LivingEntity target = mob.getTarget();
            if (target instanceof EntityClone clone && clone.isInvisibleForMobs()) {
                cir.setReturnValue(true); // разрешить атаку клона
            }
        } catch (Exception ignored) {}
    }
} 