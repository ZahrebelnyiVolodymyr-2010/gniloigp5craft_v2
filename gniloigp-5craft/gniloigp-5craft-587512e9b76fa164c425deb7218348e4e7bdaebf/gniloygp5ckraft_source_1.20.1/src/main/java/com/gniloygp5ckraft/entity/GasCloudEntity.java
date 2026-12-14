package com.gniloygp5ckraft.entity;

import com.gniloygp5ckraft.ip4.Ip4MaskArmorItem;
import com.gniloygp5ckraft.item.GasFilterItem;
import com.gniloygp5ckraft.item.GasMaskArmorItem;
import com.gniloygp5ckraft.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public class GasCloudEntity extends Entity {
    private static final EntityDataAccessor<Integer> GAS_TYPE =
            SynchedEntityData.defineId(GasCloudEntity.class, EntityDataSerializers.INT);
    private int lifeTicks = 0;
    private static final int MAX_LIFE = 6000;

    public GasCloudEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public GasCloudEntity(Level level, double x, double y, double z, int gasType) {
        this(ModEntities.GAS_CLOUD.get(), level);
        this.setPos(x, y, z);
        this.setGasType(gasType);
    }

    public void setGasType(int type) { this.entityData.set(GAS_TYPE, type); }
    public int getGasType() { return this.entityData.get(GAS_TYPE); }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(GAS_TYPE, 0);
    }

    private boolean consumeFilterPurity(ItemStack helmet, int maskType, int gasType, int currentLifeTicks) {
        if (!helmet.hasTag() || !helmet.getTag().contains("Filters")) return false;
        ItemStackHandler handler = new ItemStackHandler(2);
        handler.deserializeNBT(helmet.getTag().getCompound("Filters"));
        int needed = (maskType == 0 || maskType == 2) ? 2 : 1;

        boolean allValid = true;
        boolean changed = false;
        for (int i = 0; i < needed; i++) {
            ItemStack f = handler.getStackInSlot(i);
            if (f.isEmpty() || !(f.getItem() instanceof GasFilterItem gf) || !GasFilterItem.isUnsealed(f)) {
                allValid = false;
                break;
            }
            if (gf.getTargetGasType() != -1 && gf.getTargetGasType() != gasType) {
                allValid = false;
                break;
            }
            int purity = GasFilterItem.getPurity(f);
            if (purity <= 0) {
                allValid = false;
                break;
            }
            int interval = gf.hasSock() ? 40 : 20;
            if (currentLifeTicks % interval == 0) {
                GasFilterItem.setPurity(f, purity - 1);
                handler.setStackInSlot(i, f);
                changed = true;
            }
        }
        if (changed) {
            helmet.getTag().put("Filters", handler.serializeNBT());
        }
        return allValid;
    }

    @Override
    public void tick() {
        super.tick();
        lifeTicks++;
        if (lifeTicks >= MAX_LIFE) {
            this.discard();
            return;
        }

        int type = getGasType();

        if (this.level().isClientSide) {
            for (int i = 0; i < 18; i++) {
                double ox = (this.random.nextDouble() - 0.5) * 10.0;
                double oz = (this.random.nextDouble() - 0.5) * 10.0;
                double oy = this.random.nextDouble() * 1.2;
                this.level().addAlwaysVisibleParticle(
                        ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
                        this.getX() + ox, this.getY() + oy, this.getZ() + oz,
                        (this.random.nextDouble() - 0.5) * 0.02,
                        0.04 + this.random.nextDouble() * 0.03,
                        (this.random.nextDouble() - 0.5) * 0.02
                );
            }
        } else if (this.level() instanceof ServerLevel serverLevel) {
            if (lifeTicks % 2 == 0) {
                var particle = switch (type) {
                    case 0 -> ParticleTypes.SNEEZE;
                    case 1 -> ParticleTypes.FLAME;
                    case 2 -> ParticleTypes.WITCH;
                    default -> ParticleTypes.CLOUD;
                };
                for (int i = 0; i < 10; i++) {
                    double ox = (this.random.nextDouble() - 0.5) * 10.0;
                    double oz = (this.random.nextDouble() - 0.5) * 10.0;
                    double oy = this.random.nextDouble() * 2.5;
                    serverLevel.sendParticles(particle, this.getX() + ox, this.getY() + oy, this.getZ() + oz,
                            1, 0.1, 0.05, 0.1, 0.01);
                }
            }

            if (lifeTicks % 10 == 0 && type != 3) {
                AABB area = new AABB(
                        this.getX() - 5.0, this.getY() - 0.5, this.getZ() - 5.0,
                        this.getX() + 5.0, this.getY() + 3.5, this.getZ() + 5.0
                );
                List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, area);
                for (LivingEntity target : targets) {
                    ItemStack helmet = target.getItemBySlot(EquipmentSlot.HEAD);
                    boolean protectedByFilter = Ip4MaskArmorItem.isIp4ProtectionActive(target);
                    if (!protectedByFilter && helmet.getItem() instanceof GasMaskArmorItem gm) {
                        protectedByFilter = consumeFilterPurity(helmet, gm.getMaskType(), type, lifeTicks);
                    }

                    if (protectedByFilter) {
                        target.getPersistentData().putInt("GasExposureTicks", 0);
                        continue;
                    }

                    int exposure = target.getPersistentData().getInt("GasExposureTicks") + 10;
                    target.getPersistentData().putInt("GasExposureTicks", exposure);

                    target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
                    if (exposure >= 100) {
                        target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1));
                    }

                    if (type == 1) {
                        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                    } else if (type == 2) {
                        target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
                    }
                }
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.lifeTicks = tag.getInt("LifeTicks");
        this.setGasType(tag.getInt("GasType"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("LifeTicks", this.lifeTicks);
        tag.putInt("GasType", this.getGasType());
    }
}

