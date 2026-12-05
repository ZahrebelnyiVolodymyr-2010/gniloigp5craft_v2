package com.gniloygp5ckraft.menu;

import com.gniloygp5ckraft.item.GasMaskBagItem;
import com.gniloygp5ckraft.registry.ModMenus;
import net.minecraft.nbt.CompoundTag;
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
    private final int bagType;
    private final ItemStackHandler handler = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            bagStack.getOrCreateTag().put("BagItems", serializeNBT());
        }
    };

    public GasMaskBagMenu(int containerId, Inventory playerInv, FriendlyByteBuf extraData) {
        this(containerId, playerInv, extraData.readItem());
    }

    public GasMaskBagMenu(int containerId, Inventory playerInv, ItemStack bagStack) {
        super(ModMenus.GAS_MASK_BAG_MENU.get(), containerId);
        this.bagStack = bagStack;
        this.bagType = (bagStack.getItem() instanceof GasMaskBagItem b) ? b.getBagType() : 0;

        CompoundTag tag = bagStack.getTag();
        if (tag != null && tag.contains("BagItems")) {
            handler.deserializeNBT(tag.getCompound("BagItems"));
        }

        for (int i = 0; i < 4; i++) {
            this.addSlot(new SlotItemHandler(handler, i, 52 + i * 18, 36) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return !(stack.getItem() instanceof GasMaskBagItem);
                }
            });
        }

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(playerInv, c, 8 + c * 18, 142));
        }
    }

    public int getBagType() {
        return bagType;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack item = slot.getItem();
            copy = item.copy();
            if (index < 4) {
                if (!this.moveItemStackTo(item, 4, 40, true)) return ItemStack.EMPTY;
            } else {
                if (!this.moveItemStackTo(item, 0, 4, false)) return ItemStack.EMPTY;
            }
            if (item.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return !bagStack.isEmpty();
    }
}
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isOpen()) {
            int rx = (int) mouseX - this.leftPos;
            int ry = (int) mouseY - this.topPos;
            int type = this.menu.getBagType();

            if (type == 5) {
                if (rx >= 40 && rx <= 66 && ry >= 30 && ry <= 56 && (unfastenedMask & 1) == 0) {
                    unfastenedMask |= 1;
                    playClick(1.25F);
                    return true;
                }
                if (rx >= 108 && rx <= 130 && ry >= 22 && ry <= 64 && (unfastenedMask & 2) == 0) {
                    if ((unfastenedMask & 1) == 0) {
                        if (this.minecraft != null && this.minecraft.player != null) {
                            this.minecraft.player.displayClientMessage(Component.literal("Сначала поверните фиксатор-крутилку слева!"), true);
                        }
                        playClick(0.5F);
                        return true;
                    }
                    unfastenedMask |= 2;
                    playClick(1.45F);
                    return true;
                }
            } else if (type == 0 || type == 3) {
                if (rx >= 74 && rx <= 102 && ry >= 48 && ry <= 72) {
                    unfastenedMask = 3;
                    playClick(1.1F);
                    return true;
                }
            } else {
                if (rx >= 42 && rx <= 64 && ry >= 52 && ry <= 72 && (unfastenedMask & 1) == 0) {
                    unfastenedMask |= 1;
                    playClick(1.15F);
                    return true;
                }
                if (rx >= 112 && rx <= 134 && ry >= 52 && ry <= 72 && (unfastenedMask & 2) == 0) {
                    unfastenedMask |= 2;
                    playClick(1.25F);
                    return true;
                }
            }
            if (ry >= 16 && ry <= 76) return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void playClick(float pitch) {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.LEVER_CLICK, 0.85F, pitch);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, 8, 6, 0x404040, false);
        if (!isOpen()) {
            String hint = (this.menu.getBagType() == 5)
                    ? "Поверните крутилку и расстегните молнию!"
                    : "Расстегните застёжки на сумке!";
            g.drawCenteredString(this.font, hint, 88, 22, 0xFFE855);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        if (isOpen()) {
            this.renderTooltip(g, mouseX, mouseY);
        }
    }
}
