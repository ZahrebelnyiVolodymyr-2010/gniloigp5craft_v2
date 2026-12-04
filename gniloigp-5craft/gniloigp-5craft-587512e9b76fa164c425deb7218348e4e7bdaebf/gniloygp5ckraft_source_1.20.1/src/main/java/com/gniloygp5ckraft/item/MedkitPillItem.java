package com.gniloygp5ckraft.item;

import com.gniloygp5ckraft.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class MedkitPillItem extends Item {
    private final int pillType;

    public MedkitPillItem(Properties properties, int pillType) {
        super(properties.stacksTo(16));
        this.pillType = pillType;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (pillType == 1) {
                player.heal(6.0F);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 0));
                player.displayClientMessage(Component.literal("Введено обезболивающее!").withStyle(ChatFormatting.GREEN), true);
            } else if (pillType == 2) {
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.HUNGER);
                player.displayClientMessage(Component.literal("Сульфадиметоксин принят.").withStyle(ChatFormatting.WHITE), true);
            } else if (pillType == 3) {
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1200, 1));
                player.getPersistentData().putInt("RadExposureDose", 0);
                player.displayClientMessage(Component.literal("Цистамин принят (радиопротектор активен).").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            } else if (pillType == 4) {
                player.removeEffect(MobEffects.WITHER);
                player.removeEffect(MobEffects.WEAKNESS);
                player.displayClientMessage(Component.literal("Тетрациклин принят.").withStyle(ChatFormatting.GRAY), true);
            } else if (pillType == 5) {
                player.removeEffect(ModEffects.RADIATION.get());
                player.removeEffect(ModEffects.RADIATION_SICKNESS.get());
                player.getPersistentData().putInt("RadExposureDose", 0);
                player.displayClientMessage(Component.literal("Йодистый калий вывел радионуклиды!").withStyle(ChatFormatting.GOLD), true);
            } else if (pillType == 6) {
                player.removeEffect(MobEffects.CONFUSION);
                player.removeEffect(MobEffects.BLINDNESS);
                player.removeEffect(ModEffects.GAS_POISONING.get());
                player.getPersistentData().putInt("InvisGasBuildup", 0);
                player.displayClientMessage(Component.literal("Этаперазин снял тошноту и газовое отравление!").withStyle(ChatFormatting.AQUA), true);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8F, 1.1F);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String desc = switch (pillType) {
            case 1 -> "Срочное обезболивающее и регенерация";
            case 2 -> "Противобактериальное средство";
            case 3 -> "Радиозащитное средство №1 (сбрасывает дозу)";
            case 4 -> "Антибиотик широкого спектра";
            case 5 -> "Лечит радиацию и лучевую болезнь";
            default -> "Снимает тошноту и отравление газами";
        };
        tooltip.add(Component.literal(desc).withStyle(ChatFormatting.GRAY));
    }
}
