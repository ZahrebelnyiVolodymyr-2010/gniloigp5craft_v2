package com.gniloygp5ckraft.menu;

import com.gniloygp5ckraft.item.GasFilterItem;
import com.gniloygp5ckraft.item.GasMaskArmorItem;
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

public class GasMaskFilterMenu extends AbstractContainerMenu {
    private final Container filterContainer;
    private final ItemStack maskStack;
    private final int slotCount;
    private final boolean requiresPbfFilter;

    public GasMaskFilterMenu(int containerId, Inventory playerInv, FriendlyByteBuf extraData) {
        this(containerId, playerInv, extraData.readItem());
    }

    public GasMaskFilterMenu(int containerId, Inventory playerInv, ItemStack maskStack) {
        super(ModMenus.GAS_MASK_FILTER_MENU.get(), containerId);
        this.maskStack = maskStack;
        int type = (maskStack.getItem() instanceof GasMaskArmorItem gm) ? gm.getMaskType() : 1;
        this.requiresPbfFilter = (type == 0 || type == 2);
        this.slotCount = requiresPbfFilter ? 2 : 1;

        this.filterContainer = new SimpleContainer(slotCount) {
            @Override
            public void setChanged() {
                super.setChanged();
                saveToMask();
            }
        };

        if (!maskStack.isEmpty() && maskStack.hasTag() && maskStack.getTag().contains("Filters")) {
            ItemStackHandler handler = new ItemStackHandler(2);
            handler.deserializeNBT(maskStack.getTag().getCompound("Filters"));
            for (int i = 0; i < slotCount; i++) {
                filterContainer.setItem(i, handler.getStackInSlot(i));
            }
        }

        if (slotCount == 1) {
            this.addSlot(new FilterSlot(filterContainer, 0, 80, 26));
        } else {
            this.addSlot(new FilterSlot(filterContainer, 0, 62, 26));
            this.addSlot(new FilterSlot(filterContainer, 1, 98, 26));
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 66 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 124));
        }
    }

    public int getSlotCount() {
        return slotCount;
    }

    private class FilterSlot extends Slot {
        public FilterSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (!(stack.getItem() instanceof GasFilterItem filter)) return false;
            if (!GasFilterItem.isUnsealed(stack)) return false;
            return filter.isPbfFilter() == requiresPbfFilter;
        }
    }

    private void saveToMask() {
        if (maskStack.isEmpty()) return;
        ItemStackHandler handler = new ItemStackHandler(2);
        for (int i = 0; i < slotCount; i++) {
            handler.setStackInSlot(i, filterContainer.getItem(i));
        }
        CompoundTag tag = maskStack.getOrCreateTag();
        tag.put("Filters", handler.serializeNBT());
        int active = 0;
        for (int i = 0; i < slotCount; i++) {
            if (!filterContainer.getItem(i).isEmpty()) active++;
        }
        tag.putInt("ActiveFilters", active);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        saveToMask();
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
            if (index < slotCount) {
                if (!this.moveItemStackTo(current, slotCount, slotCount + 36, true)) return ItemStack.EMPTY;
            } else {
                if (!this.moveItemStackTo(current, 0, slotCount, false)) return ItemStack.EMPTY;
            }
            if (current.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }
}

