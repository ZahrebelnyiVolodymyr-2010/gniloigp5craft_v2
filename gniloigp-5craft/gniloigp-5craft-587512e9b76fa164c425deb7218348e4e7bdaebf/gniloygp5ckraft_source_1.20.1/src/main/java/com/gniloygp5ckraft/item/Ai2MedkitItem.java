package com.gniloygp5ckraft.item;

import com.gniloygp5ckraft.menu.Ai2MedkitMenu;
import com.gniloygp5ckraft.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;

public class Ai2MedkitItem extends Item {
    private final boolean preFilled;

    public Ai2MedkitItem(Properties properties, boolean preFilled) {
        super(properties.stacksTo(1));
        this.preFilled = preFilled;
    }

    private void ensureFilled(ItemStack stack) {
        if (!preFilled) return;
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.getBoolean("Initialized")) {
            ItemStackHandler handler = new ItemStackHandler(10);
            handler.setStackInSlot(0, new ItemStack(ModItems.SYRINGE_TUBE.get()));
            handler.setStackInSlot(1, new ItemStack(ModItems.TARENCHIK.get()));
            handler.setStackInSlot(2, new ItemStack(ModItems.SULFADIMETHOXINE.get()));
            handler.setStackInSlot(3, new ItemStack(ModItems.CYSTAMINE.get()));
            handler.setStackInSlot(4, new ItemStack(ModItems.TETRACYCLINE.get()));
            handler.setStackInSlot(5, new ItemStack(ModItems.POTASSIUM_IODIDE.get()));
            handler.setStackInSlot(6, new ItemStack(ModItems.ETAPERAZINE.get()));
            tag.put("Items", handler.serializeNBT());
            tag.putBoolean("Initialized", true);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ensureFilled(stack);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARMOR_EQUIP_GENERIC, SoundSource.PLAYERS, 0.8F, 1.2F);
            NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                    (id, inv, p) -> new Ai2MedkitMenu(id, inv, stack),
                    stack.getHoverName()
            ));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
// END

