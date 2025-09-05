package com.sekwah.reskin.mixin;

import com.sekwah.reskin.core.EntityClone;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NearestAttackableTargetGoal.class)
public class NearestAttackableTargetGoalMixin {
    @Inject(method = "findTarget", at = @At("RETURN"))
    private void reskin$ignoreOrAllowClones(CallbackInfo ci) {
        NearestAttackableTargetGoal<?> self = (NearestAttackableTargetGoal<?>) (Object) this;
        LivingEntity target = null;
        try {
            java.lang.reflect.Field field = self.getClass().getSuperclass().getDeclaredField("target");
            field.setAccessible(true);
            target = (LivingEntity) field.get(self);
            if (target instanceof EntityClone clone && !clone.isInvisibleForMobs()) {
                field.set(self, null); // сбрасываем цель, если клон невидим для мобов
            }
        } catch (Exception ignored) {}
    }
} 