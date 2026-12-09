package com.gniloygp5ckraft.ip4;

import com.gniloygp5ckraft.item.Rp6RegenCartridgeItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class Ip4MaskArmorItem extends ArmorItem {
    private final boolean hasOzkHood;

    public Ip4MaskArmorItem(ArmorMaterial material, Type type, Properties properties, boolean hasOzkHood) {
        super(material, type, properties);
        this.hasOzkHood = hasOzkHood;
    }

    public boolean hasOzkHood() {
        return hasOzkHood;
    }

    public static boolean isIp4ProtectionActive(LivingEntity entity) {
        ItemStack head = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (!(head.getItem() instanceof Ip4MaskArmorItem)) return false;
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof Ip4BagArmorItem)) return false;
        ItemStack rp6 = Ip4BagArmorItem.getStoredRp6(chest);
        return rp6.getItem() instanceof Rp6RegenCartridgeItem
                && Rp6RegenCartridgeItem.isActivated(rp6)
                && Rp6RegenCartridgeItem.getOxygenLeft(rp6) > 0;
    }

    public static boolean isIp4Suffocating(LivingEntity entity) {
        ItemStack head = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (!(head.getItem() instanceof Ip4MaskArmorItem)) return false;
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof Ip4BagArmorItem)) return false;
        ItemStack rp6 = Ip4BagArmorItem.getStoredRp6(chest);
        return rp6.getItem() instanceof Rp6RegenCartridgeItem
                && Rp6RegenCartridgeItem.isActivated(rp6)
                && Rp6RegenCartridgeItem.getOxygenLeft(rp6) == 0;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private Ip4MaskModel model;

            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                if (model == null) {
                    model = new Ip4MaskModel(Minecraft.getInstance().getEntityModels().bakeLayer(Ip4MaskModel.LAYER));
                }
                model.setOzkHood(hasOzkHood);
                return model;
            }
        });
    }

    @Override
    public @Nullable String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "gniloygp5ckraft:textures/models/armor/ip4_layer_1.png";
    }

    @Override
    public void onInventoryTick(ItemStack stack, Level level, Player player, int slotIndex, int selectedIndex) {
        if (level.isClientSide) return;
        if (player.getItemBySlot(EquipmentSlot.HEAD) != stack) return;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);

        if (!(chest.getItem() instanceof Ip4BagArmorItem)) {
            if (player.tickCount % 60 == 0) {
                player.displayClientMessage(Component.literal("ИП-4: сумка-каркас не надета — дыхание обычным воздухом").withStyle(ChatFormatting.YELLOW), true);
            }
            return;
        }

        ItemStack rp6 = Ip4BagArmorItem.getStoredRp6(chest);
        if (rp6.isEmpty() || !(rp6.getItem() instanceof Rp6RegenCartridgeItem)) {
            if (player.tickCount % 60 == 0) {
                player.displayClientMessage(Component.literal("ИП-4: в сумке нет патрона РП-6 — дыхание обычным воздухом").withStyle(ChatFormatting.YELLOW), true);
            }
            return;
        }

        if (!Rp6RegenCartridgeItem.isActivated(rp6)) {
            if (player.tickCount % 60 == 0) {
                player.displayClientMessage(Component.literal("ИП-4: пусковой брикет РП-6 не запущен — дыхание обычным воздухом").withStyle(ChatFormatting.YELLOW), true);
            }
            return;
        }

        int ox = Rp6RegenCartridgeItem.getOxygenLeft(rp6);
        if (ox > 0) {
            player.setAirSupply(player.getMaxAirSupply());
            if (player.tickCount % 20 == 0) {
                int sec = ox / 20;
                player.displayClientMessage(Component.literal("ИП-4: замкнутый цикл | РП-6: " + (sec / 60) + " мин " + (sec % 60) + " сек").withStyle(ChatFormatting.AQUA), true);
            }
        } else {
            player.setAirSupply(0);
            if (player.tickCount % 20 == 0) {
                player.hurt(level.damageSources().drown(), 3.0F);
                player.displayClientMessage(Component.literal("ВНИМАНИЕ: кислород в РП-6 закончился! УДУШЬЕ!").withStyle(ChatFormatting.DARK_RED), true);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Изолирующая шлем-маска МИА-1 (ИП-4)").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Работает только в паре с сумкой-каркасом ИП-4 и РП-6").withStyle(ChatFormatting.GRAY));
        if (hasOzkHood) {
            tooltip.add(Component.literal("+ Капюшон ОЗК").withStyle(ChatFormatting.DARK_GREEN));
        }
    }
}
