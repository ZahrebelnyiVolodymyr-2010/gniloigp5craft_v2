package com.gniloygp5ckraft.blockentity;

import com.gniloygp5ckraft.item.GasFilterItem;
import com.gniloygp5ckraft.item.GasMaskArmorItem;
import com.gniloygp5ckraft.item.GasMaskBagItem;
import com.gniloygp5ckraft.item.ManualBookItem;
import com.gniloygp5ckraft.item.Rp6RegenCartridgeItem;
import com.gniloygp5ckraft.registry.ModBlockEntities;
import com.gniloygp5ckraft.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class GasMaskCrateBlockEntity extends BlockEntity {
    private final ItemStackHandler items = new ItemStackHandler(30) {
        @Override
        protected void onContentsChanged(int slot) {
            sync();
        }
    };

    private boolean locked = true;
    private boolean lidOpen = false;
    private int manualType = -1;
    private int parchmentMask = 0;

    public GasMaskCrateBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, -1);
    }

    public GasMaskCrateBlockEntity(BlockPos pos, BlockState state, int crateType) {
        super(ModBlockEntities.GAS_MASK_CRATE_BE.get(), pos, state);
        if (crateType >= 0 && crateType <= 11) {
            fillPreset(crateType);
        }
    }

    public void upgradeToKremniy() {
        fillPreset(6);
        this.locked = false;
        this.lidOpen = true;
        sync();
    }

    public void upgradeToSangur() {
        fillPreset(8);
        this.locked = false;
        this.lidOpen = true;
        sync();
    }

    private void fillPreset(int type) {
        for (int i = 0; i < 30; i++) {
            items.setStackInSlot(i, ItemStack.EMPTY);
        }

        if (type == 7) {
            for (int i = 0; i < 30; i++) {
                items.setStackInSlot(i, new ItemStack(ModItems.RP6_CARTRIDGE.get(), 1));
            }
            manualType = 6;
            parchmentMask = 7;
            return;
        }

        if (type == 8) {
            for (int i = 0; i < 10; i++) {
                items.setStackInSlot(i, new ItemStack(ModItems.FILTER_SANGUR.get(), 1));
            }
            items.setStackInSlot(10, new ItemStack(ModItems.BAG_SANGUR.get(), 1));
            items.setStackInSlot(20, new ItemStack(ModItems.SANGUR_E2V.get(), 1));
            manualType = 7;
            parchmentMask = 7;
            return;
        }

        if (type == 9 || type == 10 || type == 11) {
            Item fItem = (type == 9) ? ModItems.FILTER_PPM_GREEN.get()
                    : ((type == 10) ? ModItems.FILTER_PPM_YELLOW.get() : ModItems.FILTER_PPM_WHITE.get());
            for (int i = 0; i < 10; i++) {
                items.setStackInSlot(i, new ItemStack(fItem, 1));
                items.setStackInSlot(10 + i, new ItemStack(ModItems.BAG_PPM88.get(), 1));
                items.setStackInSlot(20 + i, new ItemStack(ModItems.PPM88.get(), 1));
            }
            manualType = 8;
            parchmentMask = 7;
            return;
        }

        Item maskItem = switch (type) {
            case 0 -> ModItems.PBF_HAMSTER.get();
            case 1 -> ModItems.GP5.get();
            case 2 -> ModItems.PBF_HAMSTER_2.get();
            case 3 -> ModItems.GP4U.get();
            case 4 -> ModItems.SHMS_WHITE.get();
            case 5 -> ModItems.PMG_NEREKHTA.get();
            default -> ModItems.KREMNIY_2BL.get();
        };
        Item bagItem = switch (type) {
            case 0, 2 -> ModItems.BAG_PBF.get();
            case 1 -> ModItems.BAG_GP5.get();
            case 3 -> ModItems.BAG_GP4U.get();
            case 4 -> ModItems.BAG_SHMS.get();
            case 5 -> ModItems.BAG_NEREKHTA.get();
            default -> ModItems.BAG_KREMNIY.get();
        };
        Item filterItem = switch (type) {
            case 0, 2 -> ModItems.FILTER_PBF.get();
            case 5 -> ModItems.FILTER_EO18K.get();
            case 6 -> ModItems.FILTER_KREMNIY.get();
            default -> ModItems.FILTER_FPK.get();
        };

        if (type == 6) {
            items.setStackInSlot(0, new ItemStack(filterItem, 8));
            items.setStackInSlot(10, new ItemStack(bagItem, 1));
            items.setStackInSlot(20, new ItemStack(maskItem, 1));
        } else {
            for (int i = 0; i < 10; i++) {
                items.setStackInSlot(i, new ItemStack(filterItem, 1));
                items.setStackInSlot(10 + i, new ItemStack(bagItem, 1));
                items.setStackInSlot(20 + i, new ItemStack(maskItem, 1));
            }
        }
        manualType = switch (type) {
            case 0, 2 -> 0;
            case 1 -> 1;
            case 3 -> 2;
            case 4 -> 3;
            case 5 -> 4;
            default -> 5;
        };
        parchmentMask = 7;
    }

    public static ItemStack getManualStackForType(int mType) {
        return switch (mType) {
            case 0 -> new ItemStack(ModItems.MANUAL_PBF.get());
            case 1 -> new ItemStack(ModItems.MANUAL_GP5.get());
            case 2 -> new ItemStack(ModItems.MANUAL_GP4U.get());
            case 3 -> new ItemStack(ModItems.MANUAL_SHMS.get());
            case 4 -> new ItemStack(ModItems.MANUAL_NEREKHTA.get());
            case 5 -> new ItemStack(ModItems.MANUAL_KREMNIY.get());
            case 6 -> new ItemStack(ModItems.MANUAL_RP6.get());
            case 7 -> new ItemStack(ModItems.MANUAL_SANGUR.get());
            case 8 -> new ItemStack(ModItems.MANUAL_PPM88.get());
            default -> ItemStack.EMPTY;
        };
    }
    public ItemStackHandler getItems() { return items; }
    public boolean isLocked() { return locked; }
    public boolean isLidOpen() { return lidOpen; }
    public int getManualType() { return manualType; }
    public int getParchmentMask() { return parchmentMask; }

    public void unlockAndOpen() { this.locked = false; this.lidOpen = true; sync(); }
    public void setLidOpen(boolean open) { this.lidOpen = open; sync(); }
    public void closeAndLock() { this.lidOpen = false; this.locked = true; sync(); }

    private boolean isLayerEmpty(int startSlot) {
        for (int i = 0; i < 10; i++) {
            if (!items.getStackInSlot(startSlot + i).isEmpty()) return false;
        }
        return true;
    }

    public boolean interactOpenCrate(Player player) {
        if (level == null) return false;
        ItemStack held = player.getMainHandItem();

        if (!held.isEmpty()) {
            if (held.getItem() instanceof ManualBookItem mb && manualType == -1) {
                manualType = mb.getManualType();
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, worldPosition, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1.0F, 1.0F);
                player.displayClientMessage(Component.literal("Формуляр уложен в ящик").withStyle(ChatFormatting.YELLOW), true);
                sync();
                return true;
            }
            if (held.is(ModItems.PARCHMENT_PAPER.get())) {
                for (int bit : new int[]{1, 2, 4}) {
                    if ((parchmentMask & bit) == 0) {
                        parchmentMask |= bit;
                        if (!player.getAbilities().instabuild) held.shrink(1);
                        level.playSound(null, worldPosition, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, 0.9F);
                        player.displayClientMessage(Component.literal("Лист пергаментной бумаги уложен в ящик").withStyle(ChatFormatting.GOLD), true);
                        sync();
                        return true;
                    }
                }
            }
            if (held.getItem() instanceof Rp6RegenCartridgeItem) {
                for (int i = 0; i < 30; i++) {
                    if (items.getStackInSlot(i).isEmpty()) {
                        items.setStackInSlot(i, held.split(1));
                        level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
                        sync();
                        return true;
                    }
                }
                player.displayClientMessage(Component.literal("Ящик полностью заполнен (30/30)").withStyle(ChatFormatting.RED), true);
                return true;
            }
            int targetStart = -1;
            if (held.getItem() instanceof GasFilterItem) targetStart = 0;
            else if (held.getItem() instanceof GasMaskBagItem) targetStart = 10;
            else if (held.getItem() instanceof GasMaskArmorItem) targetStart = 20;

            if (targetStart == 0 || targetStart == 10 || targetStart == 20) {
                for (int i = 0; i < 10; i++) {
                    if (items.getStackInSlot(targetStart + i).isEmpty()) {
                        items.setStackInSlot(targetStart + i, held.split(1));
                        level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
                        sync();
                        return true;
                    }
                }
                player.displayClientMessage(Component.literal("Этот слой в ящике уже заполнен (10/10)").withStyle(ChatFormatting.RED), true);
                return true;
            }
        }

        if (manualType != -1) {
            ItemStack book = getManualStackForType(manualType);
            manualType = -1;
            giveOrDrop(player, book);
            level.playSound(null, worldPosition, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, 1.1F);
            player.displayClientMessage(Component.literal("Вы взяли формуляр: ").append(book.getHoverName()).withStyle(ChatFormatting.YELLOW), true);
            sync();
            return true;
        }
        if ((parchmentMask & 4) != 0) {
            parchmentMask &= ~4;
            giveOrDrop(player, new ItemStack(ModItems.PARCHMENT_PAPER.get()));
            level.playSound(null, worldPosition, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, 0.8F);
            sync();
            return true;
        }
        if (!isLayerEmpty(20)) {
            for (int i = 9; i != -1; i--) {
                ItemStack st = items.getStackInSlot(20 + i);
                if (!st.isEmpty()) {
                    items.setStackInSlot(20 + i, ItemStack.EMPTY);
                    giveOrDrop(player, st);
                    level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.9F, 1.0F);
                    sync();
                    return true;
                }
            }
        }
        if ((parchmentMask & 2) != 0) {
            parchmentMask &= ~2;
            giveOrDrop(player, new ItemStack(ModItems.PARCHMENT_PAPER.get()));
            level.playSound(null, worldPosition, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, 0.8F);
            sync();
            return true;
        }
        if (!isLayerEmpty(10)) {
            for (int i = 9; i != -1; i--) {
                ItemStack st = items.getStackInSlot(10 + i);
                if (!st.isEmpty()) {
                    items.setStackInSlot(10 + i, ItemStack.EMPTY);
                    giveOrDrop(player, st);
                    level.playSound(null, worldPosition, SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.BLOCKS, 0.9F, 1.0F);
                    sync();
                    return true;
                }
            }
        }
        if ((parchmentMask & 1) != 0) {
            parchmentMask &= ~1;
            giveOrDrop(player, new ItemStack(ModItems.PARCHMENT_PAPER.get()));
            level.playSound(null, worldPosition, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, 0.8F);
            sync();
            return true;
        }
        if (!isLayerEmpty(0)) {
            for (int i = 9; i != -1; i--) {
                ItemStack st = items.getStackInSlot(i);
                if (!st.isEmpty()) {
                    items.setStackInSlot(i, ItemStack.EMPTY);
                    giveOrDrop(player, st);
                    level.playSound(null, worldPosition, SoundEvents.ARMOR_EQUIP_IRON, SoundSource.BLOCKS, 0.9F, 1.1F);
                    sync();
                    return true;
                }
            }
        }

        player.displayClientMessage(Component.literal("Ящик пуст").withStyle(ChatFormatting.GRAY), true);
        return true;
    }

    private void giveOrDrop(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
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
        tag.put("CrateItems", items.serializeNBT());
        tag.putBoolean("Locked", locked);
        tag.putBoolean("LidOpen", lidOpen);
        tag.putInt("ManualType", manualType);
        tag.putInt("ParchmentMask", parchmentMask);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("CrateItems")) items.deserializeNBT(tag.getCompound("CrateItems"));
        locked = tag.getBoolean("Locked");
        lidOpen = tag.getBoolean("LidOpen");
        manualType = tag.contains("ManualType") ? tag.getInt("ManualType") : -1;
        parchmentMask = tag.getInt("ParchmentMask");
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
