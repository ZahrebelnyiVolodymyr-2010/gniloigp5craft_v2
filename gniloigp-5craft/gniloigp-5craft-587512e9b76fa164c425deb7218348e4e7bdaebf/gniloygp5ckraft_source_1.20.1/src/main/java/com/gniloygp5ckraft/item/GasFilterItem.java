package com.gniloygp5ckraft.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GasFilterItem extends Item {
    public static final int MAX_PURITY = 3600;
    private final boolean isPbf;
    private final boolean isEo18k;
    private final boolean hasSock;
    private final boolean isKremniy;
    private final boolean isSangur;

    public GasFilterItem(Properties properties, boolean isPbf, boolean isEo18k, boolean hasSock) {
        this(properties, isPbf, isEo18k, hasSock, false, false);
    }

    public GasFilterItem(Properties properties, boolean isPbf, boolean isEo18k, boolean hasSock, boolean isKremniy) {
        this(properties, isPbf, isEo18k, hasSock, isKremniy, false);
    }

    public GasFilterItem(Properties properties, boolean isPbf, boolean isEo18k, boolean hasSock, boolean isKremniy, boolean isSangur) {
        super(properties.stacksTo(16));
        this.isPbf = isPbf;
        this.isEo18k = isEo18k;
        this.hasSock = hasSock;
        this.isKremniy = isKremniy;
        this.isSangur = isSangur;
    }

    public boolean isPbf() { return isPbf; }
    public boolean isEo18k() { return isEo18k; }
    public boolean hasSock() { return hasSock; }
    public boolean isKremniy() { return isKremniy; }
    public boolean isSangur() { return isSangur; }

    public static boolean isUnsealed(ItemStack stack) {
        if (stack.getItem() instanceof GasFilterItem gf && (gf.isPbf || gf.isKremniy || gf.isSangur)) {
            return true;
        }
        return stack.hasTag() && stack.getTag().getBoolean("Unsealed");
    }

    public static int getPurity(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains("Purity")) return MAX_PURITY;
        return Math.max(0, Math.min(MAX_PURITY, stack.getTag().getInt("Purity")));
    }

    public static void setPurity(ItemStack stack, int purity) {
        stack.getOrCreateTag().putInt("Purity", Math.max(0, Math.min(MAX_PURITY, purity)));
    }

    public static boolean isExpired(ItemStack stack) {
        return getPurity(stack) <= 0;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 24;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                int pct = (getPurity(stack) * 100) / MAX_PURITY;
                if (!isUnsealed(stack)) {
                    player.displayClientMessage(Component.literal("Заводская пломба на месте — запаха нет.").withStyle(ChatFormatting.GREEN), true);
                } else if (pct > 50) {
                    player.displayClientMessage(Component.literal("Пахнет свежим активированным углём (" + pct + "%).").withStyle(ChatFormatting.GREEN), true);
                } else if (pct > 15) {
                    player.displayClientMessage(Component.literal("Чувствуется лёгкий запах пыли и химии (" + pct + "%).").withStyle(ChatFormatting.YELLOW), true);
                } else if (pct > 0) {
                    player.displayClientMessage(Component.literal("Сильно воняет гарью! Фильтр почти выработан (" + pct + "%).").withStyle(ChatFormatting.GOLD), true);
                } else {
                    player.displayClientMessage(Component.literal("Едкий запах газа! Фильтр полностью сдох (0%).").withStyle(ChatFormatting.RED), true);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        if (!isUnsealed(stack)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!isUnsealed(stack)) {
            CompoundTag tag = stack.getOrCreateTag();
            tag.putBoolean("Unsealed", true);
            if (!tag.contains("Purity")) tag.putInt("Purity", MAX_PURITY);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.9F, 0.65F);
            if (entity instanceof Player p && !level.isClientSide) {
                p.displayClientMessage(Component.literal("Вы сорвали заводскую пломбу с фильтра!").withStyle(ChatFormatting.YELLOW), true);
            }
        }
        return stack;
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void appendHoverText(ItemStack stack, @Nullable Level level, List tooltip, TooltipFlag flag) {
        int pct = (getPurity(stack) * 100) / MAX_PURITY;
        if (isSangur) {
            tooltip.add(Component.literal("Спец-фильтр с оранжевыми сотами для МБ-Т «Сангур-Е-2В»").withStyle(ChatFormatting.GOLD));
        } else if (isKremniy) {
            tooltip.add(Component.literal("Щёчный фильтр для правой кассеты «Кремний-2БЛ»").withStyle(ChatFormatting.GOLD));
        } else if (isPbf) {
            tooltip.add(Component.literal("Щёчный фильтр (только для ПБФ «Хомяк»)").withStyle(ChatFormatting.AQUA));
        } else if (!isUnsealed(stack)) {
            tooltip.add(Component.literal("Пломба на месте (удерживайте ПКМ, чтобы вскрыть)").withStyle(ChatFormatting.RED));
        } else {
            tooltip.add(Component.literal("Вскрыт — готов к вкручиванию").withStyle(ChatFormatting.GREEN));
        }
        ChatFormatting col = pct > 50 ? ChatFormatting.GREEN : (pct > 15 ? ChatFormatting.YELLOW : ChatFormatting.RED);
        tooltip.add(Component.literal("Ресурс очистки: " + pct + "%").withStyle(col));
        if (hasSock) {
            tooltip.add(Component.literal("Надет защитный носок (ресурс увеличен в 2 раза)").withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.literal("Shift + ПКМ с фильтром в руке — проверить по запаху").withStyle(ChatFormatting.GRAY));
    }
}
