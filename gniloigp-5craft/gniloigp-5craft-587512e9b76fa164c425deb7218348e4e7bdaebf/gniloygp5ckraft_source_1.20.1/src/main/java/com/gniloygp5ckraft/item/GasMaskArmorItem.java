package com.gniloygp5ckraft.item;

import com.gniloygp5ckraft.client.GasMaskModel;
import com.gniloygp5ckraft.menu.GasMaskFilterMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class GasMaskArmorItem extends ArmorItem {
    private final int maskType;
    private final boolean hasOzkHood;

    public GasMaskArmorItem(ArmorMaterial material, Properties properties, int maskType) {
        this(material, properties, maskType, false);
    }

    public GasMaskArmorItem(ArmorMaterial material, Properties properties, int maskType, boolean hasOzkHood) {
        super(material, Type.HELMET, properties.stacksTo(1));
        this.maskType = maskType;
        this.hasOzkHood = hasOzkHood;
    }

    public int getMaskType() {
        return maskType;
    }

    public boolean hasOzkHood() {
        return hasOzkHood;
    }

    public static int getInstalledFilterCount(ItemStack mask) {
        if (!mask.hasTag() || !mask.getTag().contains("Filters")) return 0;
        ItemStackHandler handler = new ItemStackHandler(2);
        handler.deserializeNBT(mask.getTag().getCompound("Filters"));
        int count = 0;
        if (!handler.getStackInSlot(0).isEmpty()) count++;
        if (!handler.getStackInSlot(1).isEmpty()) count++;
        return count;
    }

    public static int getInstalledFilterStyle(ItemStack mask) {
        if (!mask.hasTag() || !mask.getTag().contains("Filters")) return 0;
        ItemStackHandler handler = new ItemStackHandler(2);
        handler.deserializeNBT(mask.getTag().getCompound("Filters"));
        ItemStack f = handler.getStackInSlot(0);
        if (f.isEmpty()) f = handler.getStackInSlot(1);
        if (f.isEmpty() || !(f.getItem() instanceof GasFilterItem gf)) return 0;
        if (gf.hasSock()) return 3;
        if (gf.isEo18k()) return 2;
        return 1;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 0.8F, 1.3F);
                NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                        (id, inv, p) -> new GasMaskFilterMenu(id, inv, stack),
                        stack.getHoverName()
                ), buf -> buf.writeItem(stack));
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (hasOzkHood) {
            tooltip.add(Component.literal("Совмещен с накидкой на голову ОЗК").withStyle(ChatFormatting.DARK_GREEN));
        }
        int needed = (maskType == 0 || maskType == 2) ? 2 : 1;
        int installed = getInstalledFilterCount(stack);
        tooltip.add(Component.literal("Фильтров установлено: " + installed + "/" + needed)
                .withStyle(installed == needed ? ChatFormatting.GREEN : ChatFormatting.RED));
        tooltip.add(Component.literal("Shift + ПКМ в руке — установить/снять фильтр")
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public @Nullable String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        if (maskType == 4 || maskType == 5) {
            return "gniloygp5ckraft:textures/models/armor/shms_white_layer_1.png";
        }
        return "gniloygp5ckraft:textures/models/armor/gasmask_layer_1.png";
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                    EquipmentSlot slot, HumanoidModel<?> original) {
                int filters = getInstalledFilterCount(stack);
                int style = getInstalledFilterStyle(stack);
                return new GasMaskModel(Minecraft.getInstance().getEntityModels()
                        .bakeLayer(GasMaskModel.LAYER), maskType, filters, hasOzkHood, style);
            }
        });
    }
}


