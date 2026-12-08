package com.gniloygp5ckraft.item;

import com.gniloygp5ckraft.menu.GasMaskBagMenu;
import com.gniloygp5ckraft.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GasMaskBagItem extends ArmorItem {
    private final int bagType;

    public GasMaskBagItem(Properties properties, int bagType) {
        super(ModArmorMaterials.GAS_MASK, Type.CHESTPLATE, properties.stacksTo(1));
        this.bagType = bagType;
    }

    public int getBagType() {
        return bagType;
    }

    public static void ensureInitialized(ItemStack stack, int bagType) {
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.getBoolean("BagInitialized")) {
            tag.putBoolean("BagInitialized", true);
            ItemStackHandler handler = new ItemStackHandler(5);
            if (bagType == 0) {
                handler.setStackInSlot(4, new ItemStack(ModItems.SOAP_PENCIL.get()));
            } else if (bagType == 1) {
                handler.setStackInSlot(4, new ItemStack(ModItems.NPN_BOX.get()));
            }
            tag.put("BagItems", handler.serializeNBT());
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (bagType == 6) {
                stack.getOrCreateTag().putInt("HermValveTurns", 0);
            }
            return super.use(level, player, hand);
        }

        if (bagType == 6) {
            CompoundTag tag = stack.getOrCreateTag();
            int turns = tag.getInt("HermValveTurns");
            if (turns < 2) {
                turns++;
                tag.putInt("HermValveTurns", turns);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 1.0F, 0.55F + turns * 0.15F);
                if (!level.isClientSide) {
                    String msg = (turns == 1)
                            ? "Скрип вентиля гермодвери: оборот 1/3 (сорвана пломба)..."
                            : "Скрип вентиля гермодвери: оборот 2/3 (сброшено давление)...";
                    player.displayClientMessage(Component.literal(msg).withStyle(ChatFormatting.GOLD), true);
                }
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
            } else {
                tag.putInt("HermValveTurns", 0);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.9F, 1.2F);
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.literal("Оборот 3/3: Вентиль гермодвери откручен! Сумка открыта!").withStyle(ChatFormatting.GREEN), true);
                }
            }
        }

        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            ensureInitialized(stack, bagType);
            NetworkHooks.openScreen(sp, new SimpleMenuProvider(
                    (id, inv, p) -> new GasMaskBagMenu(id, inv, stack),
                    stack.getHoverName()
            ), buf -> buf.writeItem(stack));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public @Nullable String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "gniloygp5ckraft:textures/models/armor/bag_" + bagType + "_layer_1.png";
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void appendHoverText(ItemStack stack, @Nullable Level level, List tooltip, TooltipFlag flag) {
        String fastener = switch (bagType) {
            case 0 -> "Застёжка: 1 пуговица (внутри мыльный карандаш)";
            case 1 -> "Застёжка: 2 пуговицы (внутри шайба НПН)";
            case 2 -> "Застёжка: 2 турникетные кнопки";
            case 3 -> "Застёжка: ремешок с пряжкой";
            case 5 -> "Застёжка: молния и фастекс";
            case 6 -> "Застёжка: ВЕНТИЛЬ ОТ ГЕРМОДВЕРИ (крутить 3× ПКМ!)";
            default -> "Застёжка: 2 турникетные кнопки";
        };
        tooltip.add(Component.literal(fastener).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("ПКМ — расстегнуть и открыть | Shift + ПКМ — надеть через плечо")
                .withStyle(ChatFormatting.GRAY));
    }
}

