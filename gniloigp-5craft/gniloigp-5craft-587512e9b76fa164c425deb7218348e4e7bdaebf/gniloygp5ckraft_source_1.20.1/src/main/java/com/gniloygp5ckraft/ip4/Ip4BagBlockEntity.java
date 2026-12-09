package com.gniloygp5ckraft.ip4;

import com.gniloygp5ckraft.item.Rp6RegenCartridgeItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class Ip4BagBlockEntity extends BlockEntity {
    private ItemStack rp6Stack = ItemStack.EMPTY;
    private ItemStack maskStack = ItemStack.EMPTY;
    private boolean open = false;
    private boolean pickedUpCleanly = false;

    public Ip4BagBlockEntity(BlockPos pos, BlockState state) {
        super(Ip4Registry.IP4_BAG_BE.get(), pos, state);
    }

    public ItemStack getRp6Stack() { return rp6Stack; }
    public ItemStack getMaskStack() { return maskStack; }
    public boolean isOpen() { return open; }
    public boolean isPickedUpCleanly() { return pickedUpCleanly; }

    public void loadFromBagItem(ItemStack bagItem) {
        this.rp6Stack = Ip4BagArmorItem.getStoredRp6(bagItem);
        this.maskStack = Ip4BagArmorItem.getStoredMask(bagItem);
        sync();
    }

    public ItemStack exportToBagItem() {
        ItemStack bag = new ItemStack(Ip4Registry.BAG_IP4.get());
        Ip4BagArmorItem.setStoredRp6(bag, rp6Stack);
        Ip4BagArmorItem.setStoredMask(bag, maskStack);
        return bag;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, Ip4BagBlockEntity be) {
        if (!be.rp6Stack.isEmpty() && be.rp6Stack.getItem() instanceof Rp6RegenCartridgeItem) {
            be.rp6Stack.inventoryTick(level, null, -1, false);
            if (level.getGameTime() % 20 == 0) be.sync();
        }
    }

    public InteractionResult interact(Player player, BlockHitResult hit) {
        if (level == null) return InteractionResult.PASS;
        ItemStack held = player.getMainHandItem();

        if (player.isShiftKeyDown()) {
            if (open) {
                open = false;
                level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 1.3F);
                player.displayClientMessage(Component.literal("Сумка ИП-4 застёгнута").withStyle(ChatFormatting.GREEN), true);
                sync();
            } else {
                pickedUpCleanly = true;
                ItemStack bag = exportToBagItem();
                if (!player.getInventory().add(bag)) player.drop(bag, false);
                level.playSound(null, worldPosition, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.0F, 1.1F);
                level.removeBlock(worldPosition, false);
            }
            return InteractionResult.SUCCESS;
        }

        if (!open) {
            open = true;
            level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.8F, 1.3F);
            player.displayClientMessage(Component.literal("Клапан сумки ИП-4 открыт (Shift + ПКМ — застегнуть)").withStyle(ChatFormatting.YELLOW), true);
            sync();
            return InteractionResult.SUCCESS;
        }

        if (!held.isEmpty()) {
            if (held.getItem() instanceof Rp6RegenCartridgeItem && rp6Stack.isEmpty()) {
                rp6Stack = held.split(1);
                level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 0.9F);
                player.displayClientMessage(Component.literal("РП-6 закреплён в верхнем отсеке каркаса").withStyle(ChatFormatting.GOLD), true);
                sync();
                return InteractionResult.SUCCESS;
            }
            if (held.getItem() instanceof Ip4MaskArmorItem && maskStack.isEmpty()) {
                maskStack = held.split(1);
                level.playSound(null, worldPosition, SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.BLOCKS, 1.0F, 1.0F);
                player.displayClientMessage(Component.literal("Шлем-маска уложена в нижний отсек").withStyle(ChatFormatting.AQUA), true);
                sync();
                return InteractionResult.SUCCESS;
            }
        }

        double localY = hit.getLocation().y - worldPosition.getY();
        if (localY >= 0.34D && !rp6Stack.isEmpty()) {
            giveOrDrop(player, rp6Stack);
            rp6Stack = ItemStack.EMPTY;
            level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
            player.displayClientMessage(Component.literal("Вы достали патрон РП-6 из верхнего отсека").withStyle(ChatFormatting.YELLOW), true);
            sync();
            return InteractionResult.SUCCESS;
        }
        if (!maskStack.isEmpty()) {
            giveOrDrop(player, maskStack);
            maskStack = ItemStack.EMPTY;
            level.playSound(null, worldPosition, SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.BLOCKS, 1.0F, 1.1F);
            player.displayClientMessage(Component.literal("Вы достали шлем-маску из нижнего отсека").withStyle(ChatFormatting.AQUA), true);
            sync();
            return InteractionResult.SUCCESS;
        }
        if (!rp6Stack.isEmpty()) {
            giveOrDrop(player, rp6Stack);
            rp6Stack = ItemStack.EMPTY;
            level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
            sync();
            return InteractionResult.SUCCESS;
        }

        open = false;
        level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 1.3F);
        sync();
        return InteractionResult.SUCCESS;
    }

    private void giveOrDrop(Player player, ItemStack st) {
        if (!player.getInventory().add(st)) player.drop(st, false);
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("Open", open);
        if (!rp6Stack.isEmpty()) tag.put("Rp6", rp6Stack.save(new CompoundTag()));
        if (!maskStack.isEmpty()) tag.put("Mask", maskStack.save(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        open = tag.getBoolean("Open");
        rp6Stack = tag.contains("Rp6") ? ItemStack.of(tag.getCompound("Rp6")) : ItemStack.EMPTY;
        maskStack = tag.contains("Mask") ? ItemStack.of(tag.getCompound("Mask")) : ItemStack.EMPTY;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

