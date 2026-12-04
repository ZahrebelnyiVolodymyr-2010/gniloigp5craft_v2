package com.gniloygp5ckraft.item;

import com.google.common.collect.ImmutableMap;
import com.gniloygp5ckraft.GniloyGp5cKraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public enum ModArmorMaterials implements ArmorMaterial {
    GAS_MASK;

    @Override public int getDurabilityForType(ArmorItem.Type type) { return 180; }
    @Override public int getDefenseForType(ArmorItem.Type type) { return type == ArmorItem.Type.HELMET ? 1 : 0; }
    @Override public int getEnchantmentValue() { return 5; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
    @Override public String getName() { return GniloyGp5cKraft.MODID + ":gasmask"; }
    @Override public float getToughness() { return 0.0F; }
    @Override public float getKnockbackResistance() { return 0.0F; }
}
