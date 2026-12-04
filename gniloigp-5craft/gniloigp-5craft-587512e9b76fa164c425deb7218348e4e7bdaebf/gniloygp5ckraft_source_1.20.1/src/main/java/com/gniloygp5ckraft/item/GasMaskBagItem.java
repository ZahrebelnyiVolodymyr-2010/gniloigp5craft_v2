package com.gniloygp5ckraft.item;

import com.gniloygp5ckraft.menu.GasMaskBagMenu;
import com.gniloygp5ckraft.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
    // 0 = ГП-4у (1 белая пуговица + мыльный карандаш)
    // 1 = ГП-5 (2 черные пуговицы + шайба НПН)
    // 2 = Нерехта (2 турникетные кнопки)
    // 3 = ШМС (кожаный ремешок с пряжкой)
    // 4 = ПБФ Хомяк (2 турникетные кнопки)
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
            return super.use(level, player, hand);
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
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String fastener = switch (bagType) {
            case 0 -> "Застёжка: 1 пуговица (внутри мыльный карандаш)";
            case 1 -> "Застёжка: 2 пуговицы (внутри шайба НПН)";
            case 2 -> "Застёжка: 2 турникетные кнопки";
            case 3 -> "Застёжка: ремешок с пряжкой";
            default -> "Застёжка: 2 турникетные кнопки";
        };
        tooltip.add(Component.literal(fastener).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("ПКМ — расстегнуть и открыть | Shift + ПКМ — надеть через плечо")
                .withStyle(ChatFormatting.GRAY));
    }
}

