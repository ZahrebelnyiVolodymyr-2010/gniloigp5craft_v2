package com.gniloygp5ckraft.menu;

import com.gniloygp5ckraft.item.GasMaskBagItem;
import com.gniloygp5ckraft.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class GasMaskBagMenu extends AbstractContainerMenu {
    private final ItemStack bagStack;
    private final ItemStackHandler handler;
    private boolean unlocked = false;

    public GasMaskBagMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readItem());
    }

    public GasMaskBagMenu(int id, Inventory playerInv, ItemStack bagStack) {
        super(ModMenus.GAS_MASK_BAG_MENU.get(), id);
        this.bagStack = bagStack;
        this.handler = new ItemStackHandler(5) {
            @Override
            protected void onContentsChanged(int slot) {
                bagStack.getOrCreateTag().put("BagItems", serializeNBT());
            }
        };

        int bType = (bagStack.getItem() instanceof GasMaskBagItem b) ? b.getBagType() : 0;
        GasMaskBagItem.ensureInitialized(bagStack, bType);
        if (bagStack.hasTag() && bagStack.getTag().contains("BagItems")) {
            handler.deserializeNBT(bagStack.getTag().getCompound("BagItems"));
        }

        for (int i = 0; i < 5; i++) {
            final int slotIdx = i;
            this.addSlot(new SlotItemHandler(handler, slotIdx, 44 + i * 18, 36) {
                @Override
                public boolean isActive() {
                    return unlocked;
                }
            });
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18) {
                    @Override
                    public boolean isActive() {
                        return unlocked;
                    }
                });
            }
        }

        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142) {
                @Override
                public boolean isActive() {
                    return unlocked;
                }
            });
        }
    }

    public ItemStack getBagStack() {
        return bagStack;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (!unlocked) return ItemStack.EMPTY;
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack raw = slot.getItem();
            copy = raw.copy();
            if (index == 0 || index == 1 || index == 2 || index == 3 || index == 4) {
                if (!this.moveItemStackTo(raw, 5, 41, true)) return ItemStack.EMPTY;
            } else if (!this.moveItemStackTo(raw, 0, 5, false)) {
                return ItemStack.EMPTY;
            }
            if (raw.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getMainHandItem() == bagStack || player.getOffhandItem() == bagStack;
    }
}

