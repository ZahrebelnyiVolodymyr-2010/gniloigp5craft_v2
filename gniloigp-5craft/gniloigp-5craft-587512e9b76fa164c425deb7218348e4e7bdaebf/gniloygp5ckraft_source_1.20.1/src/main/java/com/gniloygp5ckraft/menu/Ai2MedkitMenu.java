package com.gniloygp5ckraft.menu;

import com.gniloygp5ckraft.item.Ai2MedkitItem;
import com.gniloygp5ckraft.registry.ModMenus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

public class Ai2MedkitMenu extends AbstractContainerMenu {
    private final Container medkitContainer;
    private final ItemStack medkitStack;

    public Ai2MedkitMenu(int containerId, Inventory playerInv, FriendlyByteBuf extraData) {
        this(containerId, playerInv, ItemStack.EMPTY);
    }

    public Ai2MedkitMenu(int containerId, Inventory playerInv, ItemStack medkitStack) {
        super(ModMenus.AI2_MEDKIT_MENU.get(), containerId);
        this.medkitStack = medkitStack;
        this.medkitContainer = new SimpleContainer(10) {
            @Override
            public void setChanged() {
                super.setChanged();
                saveToStack();
            }
        };

        if (!medkitStack.isEmpty() && medkitStack.hasTag() && medkitStack.getTag().contains("Items")) {
            ItemStackHandler handler = new ItemStackHandler(10);
            handler.deserializeNBT(medkitStack.getTag().getCompound("Items"));
            for (int i = 0; i < 10; i++) {
                medkitContainer.setItem(i, handler.getStackInSlot(i));
            }
        }

        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 5; col++) {
                this.addSlot(new Slot(medkitContainer, col + row * 5, 44 + col * 18, 20 + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return !(stack.getItem() instanceof Ai2MedkitItem);
                    }
                });
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 68 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 126));
        }
    }

    private void saveToStack() {
        if (medkitStack.isEmpty()) return;
        ItemStackHandler handler = new ItemStackHandler(10);
        for (int i = 0; i < 10; i++) {
            handler.setStackInSlot(i, medkitContainer.getItem(i));
        }
        CompoundTag tag = medkitStack.getOrCreateTag();
        tag.put("Items", handler.serializeNBT());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        saveToStack();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            result = current.copy();
            if (index < 10) {
                if (!this.moveItemStackTo(current, 10, 46, true)) return ItemStack.EMPTY;
            } else {
                if (current.getItem() instanceof Ai2MedkitItem) return ItemStack.EMPTY;
                if (!this.moveItemStackTo(current, 0, 10, false)) return ItemStack.EMPTY;
            }
            if (current.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }
}
