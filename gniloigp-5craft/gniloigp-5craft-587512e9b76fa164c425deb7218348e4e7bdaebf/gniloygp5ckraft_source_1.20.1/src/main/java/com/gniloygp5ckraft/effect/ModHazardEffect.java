package com.gniloygp5ckraft.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class ModHazardEffect extends MobEffect {
    private final int hazardType;

    public ModHazardEffect(int hazardType, int color) {
        super(MobEffectCategory.HARMFUL, color);
        this.hazardType = hazardType;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) return;

        if (hazardType == 0) {
            entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, false, false));
            if (entity.tickCount % 40 == 0) {
                entity.hurt(entity.damageSources().magic(), 1.5F);
            }
        } else if (hazardType == 1) {
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0, false, false));
            if (entity.tickCount % 50 == 0) {
                entity.hurt(entity.damageSources().magic(), 1.0F);
            }
        } else if (hazardType == 2) {
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, false, false));
            if (entity.tickCount % 35 == 0) {
                entity.hurt(entity.damageSources().magic(), 2.0F);
            }
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
