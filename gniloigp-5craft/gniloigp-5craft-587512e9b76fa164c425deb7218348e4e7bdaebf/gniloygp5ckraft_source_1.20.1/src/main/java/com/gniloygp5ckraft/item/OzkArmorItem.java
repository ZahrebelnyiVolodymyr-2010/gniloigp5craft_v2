package com.gniloygp5ckraft.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class OzkArmorItem extends ArmorItem {
    public OzkArmorItem(ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public @Nullable String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        if (slot == EquipmentSlot.LEGS) {
            return "gniloygp5ckraft:textures/models/armor/ozk_layer_2.png";
        }
        return "gniloygp5ckraft:textures/models/armor/ozk_layer_1.png";
    }

    @Override
    public void onInventoryTick(ItemStack stack, Level level, Player player, int slotIndex, int selectedIndex) {
        if (level.isClientSide || this.type != Type.CHESTPLATE) return;
        if (player.tickCount % 40 != 0) return;

        boolean hasHead = (player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof GasMaskArmorItem)
                || (player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof OzkArmorItem);
        boolean hasChest = player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof OzkArmorItem;
        boolean hasLegs = player.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof OzkArmorItem;
        boolean hasFeet = player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof OzkArmorItem;

        if (hasHead && hasChest && hasLegs && hasFeet) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0, false, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0, false, false, true));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Комплект химзащиты ОЗК").withStyle(ChatFormatting.DARK_GREEN));
        tooltip.add(Component.literal("Полный комплект дает защиту и огнестойкость").withStyle(ChatFormatting.GRAY));
    }
}

