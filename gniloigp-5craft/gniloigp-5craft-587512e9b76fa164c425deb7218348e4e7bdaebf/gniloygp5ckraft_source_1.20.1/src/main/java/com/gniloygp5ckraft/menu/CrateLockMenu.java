package com.gniloygp5ckraft.menu;

import com.gniloygp5ckraft.blockentity.GasMaskCrateBlockEntity;
import com.gniloygp5ckraft.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class CrateLockMenu extends AbstractContainerMenu {
    private final BlockPos pos;

    public CrateLockMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, buf.readBlockPos());
    }

    public CrateLockMenu(int id, Inventory inv, BlockPos pos) {
        super(ModMenus.CRATE_LOCK_MENU.get(), id);
        this.pos = pos;
    }

    public BlockPos getPos() {
        return pos;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId == 1 && player.level().getBlockEntity(pos) instanceof GasMaskCrateBlockEntity crate) {
            crate.unlockAndOpen();
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }
}
