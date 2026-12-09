package com.gniloygp5ckraft.ip4;

import com.gniloygp5ckraft.item.OzkArmorItem;
import com.gniloygp5ckraft.item.Rp6RegenCartridgeItem;
import com.gniloygp5ckraft.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Ip4BagArmorItem extends OzkArmorItem {
    private final Block bagBlock;

    public Ip4BagArmorItem(Block bagBlock, ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
        this.bagBlock = bagBlock;
    }

    public static ItemStack createFullBag() {
        ItemStack bag = new ItemStack(Ip4Registry.BAG_IP4.get());
        setStoredRp6(bag, new ItemStack(ModItems.RP6_CARTRIDGE.get()));
        setStoredMask(bag, new ItemStack(Ip4Registry.IP4_MASK.get()));
        return bag;
    }

    public static ItemStack getStoredRp6(ItemStack bag) {
        if (!bag.hasTag() || !bag.getTag().contains("StoredRp6")) return ItemStack.EMPTY;
        return ItemStack.of(bag.getTag().getCompound("StoredRp6"));
    }

    public static void setStoredRp6(ItemStack bag, ItemStack rp6) {
        CompoundTag tag = bag.getOrCreateTag();
        if (rp6.isEmpty()) tag.remove("StoredRp6");
        else tag.put("StoredRp6", rp6.save(new CompoundTag()));
    }

    public static ItemStack getStoredMask(ItemStack bag) {
        if (!bag.hasTag() || !bag.getTag().contains("StoredMask")) return ItemStack.EMPTY;
        return ItemStack.of(bag.getTag().getCompound("StoredMask"));
    }

    public static void setStoredMask(ItemStack bag, ItemStack mask) {
        CompoundTag tag = bag.getOrCreateTag();
        if (mask.isEmpty()) tag.remove("StoredMask");
        else tag.put("StoredMask", mask.save(new CompoundTag()));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
        Player player = ctx.getPlayer();
        if (!level.getBlockState(pos).canBeReplaced()) return InteractionResult.FAIL;

        if (!level.isClientSide) {
            Direction facing = (player != null) ? player.getHorizontalDirection().getOpposite() : Direction.NORTH;
            BlockState state = bagBlock.defaultBlockState().setValue(Ip4BagBlock.FACING, facing);
            level.setBlock(pos, state, 3);
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof Ip4BagBlockEntity bagBe) {
                bagBe.loadFromBagItem(ctx.getItemInHand());
            }
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 0.9F);
            if (player == null || !player.getAbilities().instabuild) {
                ctx.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public @Nullable String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "gniloygp5ckraft:textures/models/armor/bag_ip4_layer_1.png";
    }

    @Override
    public void onInventoryTick(ItemStack stack, Level level, Player player, int slotIndex, int selectedIndex) {
        super.onInventoryTick(stack, level, player, slotIndex, selectedIndex);
        if (level.isClientSide) return;

        ItemStack rp6 = getStoredRp6(stack);
        if (!rp6.isEmpty() && rp6.getItem() instanceof Rp6RegenCartridgeItem) {
            rp6.inventoryTick(level, player, -1, false);
            setStoredRp6(stack, rp6);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Сумка-каркас ИП-4 (заменяет куртку ОЗК)").withStyle(ChatFormatting.DARK_GREEN));
        ItemStack rp6 = getStoredRp6(stack);
        ItemStack mask = getStoredMask(stack);

        if (rp6.isEmpty()) {
            tooltip.add(Component.literal("• Верхний отсек: [Пусто — под РП-6]").withStyle(ChatFormatting.GRAY));
        } else if (Rp6RegenCartridgeItem.isActivated(rp6)) {
            int sec = Rp6RegenCartridgeItem.getOxygenLeft(rp6) / 20;
            tooltip.add(Component.literal("• Верхний отсек: РП-6 АКТИВЕН (" + (sec / 60) + "м " + (sec % 60) + "с)").withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.literal("• Верхний отсек: РП-6 (не запущен)").withStyle(ChatFormatting.YELLOW));
        }

        if (mask.isEmpty()) {
            tooltip.add(Component.literal("• Нижний отсек: [Пусто — под маску ИП-4]").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.literal("• Нижний отсек: ").append(mask.getHoverName()).withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.literal("ПКМ по земле — поставить и открыть отсеки").withStyle(ChatFormatting.GOLD));
    }
}

