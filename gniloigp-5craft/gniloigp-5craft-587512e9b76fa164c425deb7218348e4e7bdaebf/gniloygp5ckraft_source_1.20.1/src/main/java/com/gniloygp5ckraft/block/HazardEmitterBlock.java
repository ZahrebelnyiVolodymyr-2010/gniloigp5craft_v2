package com.gniloygp5ckraft.block;

import com.gniloygp5ckraft.ip4.Ip4MaskArmorItem;
import com.gniloygp5ckraft.item.GasFilterItem;
import com.gniloygp5ckraft.item.GasMaskArmorItem;
import com.gniloygp5ckraft.item.OzkArmorItem;
import com.gniloygp5ckraft.item.Rp6RegenCartridgeItem;
import com.gniloygp5ckraft.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class HazardEmitterBlock extends Block {
    private final int hazardKind;

    public HazardEmitterBlock(Properties properties, int hazardKind) {
        super(properties);
        this.hazardKind = hazardKind;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, 10);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, 10);

        double radius = (hazardKind == 4) ? 15.0 : ((hazardKind == 3) ? 10.0 : 15.0);
        AABB box = new AABB(
                pos.getX() - radius, pos.getY() - radius, pos.getZ() - radius,
                pos.getX() + 1.0 + radius, pos.getY() + 1.0 + radius, pos.getZ() + 1.0 + radius
        );

        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box);
        for (LivingEntity entity : entities) {
            if (hazardKind == 0 || hazardKind == 1 || hazardKind == 2) {
                handleInvisibleGas(entity);
            } else {
                handleRadiation(level, entity, hazardKind == 4);
            }
        }
    }

    private void handleInvisibleGas(LivingEntity target) {
        ItemStack helmet = target.getItemBySlot(EquipmentSlot.HEAD);
        boolean protectedByMask = Ip4MaskArmorItem.isIp4ProtectionActive(target);

        if (!protectedByMask && helmet.getItem() instanceof GasMaskArmorItem gm) {
            List<ItemStack> filters = GasMaskArmorItem.getInstalledFilters(helmet);
            int needed = (gm.getMaskType() == 0 || gm.getMaskType() == 2) ? 2 : 1;
            if (filters.size() >= needed) {
                boolean ok = true;
                boolean changed = false;
                for (int i = 0; i < needed; i++) {
                    ItemStack f = filters.get(i);
                    if (f.getItem() instanceof Rp6RegenCartridgeItem) {
                        if (!Rp6RegenCartridgeItem.isActivated(f) || Rp6RegenCartridgeItem.getOxygenLeft(f) == 0) {
                            ok = false;
                            break;
                        }
                        continue;
                    }
                    if (!(f.getItem() instanceof GasFilterItem gf) || !GasFilterItem.isUnsealed(f)) {
                        ok = false;
                        break;
                    }
                    if (gf.getTargetGasType() != -1 && gf.getTargetGasType() != hazardKind) {
                        ok = false;
                        break;
                    }
                    int purity = GasFilterItem.getPurity(f);
                    if (purity == 0) {
                        ok = false;
                        break;
                    }
                    int interval = gf.hasSock() ? 40 : 20;
                    if (target.tickCount % interval == 0) {
                        GasFilterItem.setPurity(f, purity - 1);
                        changed = true;
                    }
                }
                if (changed) {
                    GasMaskArmorItem.saveInstalledFilters(helmet, filters);
                }
                protectedByMask = ok;
            }
        }

        CompoundTag data = target.getPersistentData();
        int buildup = data.getInt("InvisGasBuildup");

        if (protectedByMask) {
            if (buildup > 0) data.putInt("InvisGasBuildup", Math.max(0, buildup - 10));
            return;
        }

        buildup += 10;
        data.putInt("InvisGasBuildup", buildup);

        if (buildup == 20 || buildup == 30) {
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0));
        } else if (buildup == 40 || buildup == 50) {
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
            if (hazardKind == 1) target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
            else target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
        } else if (buildup >= 60) {
            int duration = (hazardKind == 2) ? 900 : 600;
            target.addEffect(new MobEffectInstance(ModEffects.GAS_POISONING.get(), duration, hazardKind == 2 ? 1 : 0));
            if (hazardKind == 1) target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
        }
    }

    private void handleRadiation(ServerLevel level, LivingEntity target, boolean isEnriched) {
        if (target.tickCount % 20 == 0) {
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.35F, isEnriched ? 1.9F : 1.5F);
        }

        if (Ip4MaskArmorItem.isIp4ProtectionActive(target)) {
            return;
        }

        boolean hasHead = (target.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof GasMaskArmorItem)
                || (target.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof OzkArmorItem)
                || (target.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof Ip4MaskArmorItem);
        boolean hasChest = target.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof OzkArmorItem;
        boolean hasLegs = target.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof OzkArmorItem;
        boolean hasFeet = target.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof OzkArmorItem;
        boolean fullSuit = hasHead && hasChest && hasLegs && hasFeet;

        CompoundTag data = target.getPersistentData();
        int radDose = data.getInt("RadExposureDose");

        if (fullSuit) {
            radDose += isEnriched ? 2 : 1;
            data.putInt("RadExposureDose", radDose);
            if (radDose >= 3600) {
                target.addEffect(new MobEffectInstance(ModEffects.RADIATION_SICKNESS.get(), 2400, 0));
            }
        } else {
            radDose += isEnriched ? 5 : 3;
            data.putInt("RadExposureDose", radDose);
            target.addEffect(new MobEffectInstance(ModEffects.RADIATION.get(), 200, isEnriched ? 1 : 0));
            if (radDose >= 3600) {
                target.addEffect(new MobEffectInstance(ModEffects.RADIATION_SICKNESS.get(), 2400, isEnriched ? 1 : 0));
            }
        }
    }
}
