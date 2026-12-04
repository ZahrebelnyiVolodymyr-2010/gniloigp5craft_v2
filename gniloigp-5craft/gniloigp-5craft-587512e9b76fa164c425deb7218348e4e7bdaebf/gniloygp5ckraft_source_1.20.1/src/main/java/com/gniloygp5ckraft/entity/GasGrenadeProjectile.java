package com.gniloygp5ckraft.entity;

import com.gniloygp5ckraft.registry.ModEntities;
import com.gniloygp5ckraft.registry.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class GasGrenadeProjectile extends ThrowableItemProjectile {
    private int gasType = 0;

    public GasGrenadeProjectile(EntityType<? extends GasGrenadeProjectile> type, Level level) {
        super(type, level);
    }

    public GasGrenadeProjectile(Level level, LivingEntity shooter, int gasType) {
        super(ModEntities.GAS_GRENADE_PROJECTILE.get(), shooter, level);
        this.gasType = gasType;
    }

    @Override
    protected Item getDefaultItem() {
        return switch (gasType) {
            case 1 -> ModItems.GAS_GRENADE_YELLOW.get();
            case 2 -> ModItems.GAS_GRENADE_PURPLE.get();
            case 3 -> ModItems.GAS_GRENADE_WHITE.get();
            default -> ModItems.GAS_GRENADE_GREEN.get();
        };
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, 0.9F);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.2F, 0.7F);
            GasCloudEntity cloud = new GasCloudEntity(this.level(), this.getX(), this.getY(), this.getZ(), gasType);
            this.level().addFreshEntity(cloud);
            this.discard();
        }
    }
}
