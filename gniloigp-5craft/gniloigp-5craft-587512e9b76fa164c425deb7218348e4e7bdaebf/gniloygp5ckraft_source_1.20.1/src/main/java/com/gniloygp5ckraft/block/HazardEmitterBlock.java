package com.gniloygp5ckraft.block;

import com.gniloygp5ckraft.item.GasFilterItem;
import com.gniloygp5ckraft.item.GasMaskArmorItem;
import com.gniloygp5ckraft.item.OzkArmorItem;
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
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public class HazardEmitterBlock extends Block {
    // 0=Хлор(R15), 1=Слезоточивый(R15), 2=Зарин(R15), 3=Урановая руда(20x20), 4=Обогащенный уран(30x30)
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
        boolean protectedByMask = false;

        if (helmet.getItem() instanceof GasMaskArmorItem gm && helmet.hasTag() && helmet.getTag().contains("Filters")) {
            ItemStackHandler handler = new ItemStackHandler(2);
            handler.deserializeNBT(helmet.getTag().getCompound("Filters"));
            int needed = (gm.getMaskType() == 0 || gm.getMaskType() == 2) ? 2 : 1;
            boolean ok = true;
            boolean changed = false;

            for (int i = 0; i < needed; i++) {
                ItemStack f = handler.getStackInSlot(i);
                if (f.isEmpty() || !(f.getItem() instanceof GasFilterItem gf) || !GasFilterItem.isUnsealed(f)) {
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
                    handler.setStackInSlot(i, f);
                    changed = true;
                }
            }
            if (changed) {
                helmet.getTag().put("Filters", handler.serializeNBT());
            }
            protectedByMask = ok;
        }

        CompoundTag data = target.getPersistentData();
        int buildup = data.getInt("InvisGasBuildup");

        if (protectedByMask) {
            if (buildup > 0) data.putInt("InvisGasBuildup", Math.max(0, buildup - 10));
            return;
        }

        // Постепенное ухудшение состояния внутри невидимого газа
        buildup += 10;
        data.putInt("InvisGasBuildup", buildup);

        if (buildup == 20 || buildup == 30) {
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0));
        } else if (buildup == 40 || buildup == 50) {
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
            if (hazardKind == 1) target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
            else target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
        } else if (buildup >= 60) {
            // Накладывается длительный эффект «Отравление газами», который остаётся даже после выхода из зоны!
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

        boolean hasHead = (target.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof GasMaskArmorItem)
                || (target.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof OzkArmorItem);
        boolean hasChest = target.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof OzkArmorItem;
        boolean hasLegs = target.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof OzkArmorItem;
        boolean hasFeet = target.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof OzkArmorItem;
        boolean fullSuit = hasHead && hasChest && hasLegs && hasFeet;

        CompoundTag data = target.getPersistentData();
        int radDose = data.getInt("RadExposureDose");

        if (fullSuit) {
            // В защитном костюме ОЗК доза копится медленно, но при долгом нахождении всё равно пробивает лучевую болезнь!
            radDose += isEnriched ? 6 : 3;
            data.putInt("RadExposureDose", radDose);

            if (radDose >= 180) {
                target.addEffect(new MobEffectInstance(ModEffects.RADIATION_SICKNESS.get(), 2400, 0));
            }
        } else {
            // Без полной защиты ОЗК сразу идёт облучение и быстрый переход в лучевую болезнь
            radDose += isEnriched ? 25 : 12;
            data.putInt("RadExposureDose", radDose);
            target.addEffect(new MobEffectInstance(ModEffects.RADIATION.get(), 200, isEnriched ? 1 : 0));

            if (radDose >= 120) {
                target.addEffect(new MobEffectInstance(ModEffects.RADIATION_SICKNESS.get(), 2400, isEnriched ? 1 : 0));
            }
        }
    }
}
