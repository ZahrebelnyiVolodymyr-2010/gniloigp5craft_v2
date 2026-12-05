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
    public static final int MAX_PURITY = 36000;
    private final boolean isPbf;
    private final boolean isEo18k;
    private final boolean hasSock;
    private final boolean isKremniy;

    public GasFilterItem(Properties properties, boolean isPbf, boolean isEo18k, boolean hasSock) {
        this(properties, isPbf, isEo18k, hasSock, false);
    }

    public GasFilterItem(Properties properties, boolean isPbf, boolean isEo18k, boolean hasSock, boolean isKremniy) {
        super(properties.stacksTo(isKremniy ? 16 : 1));
        this.isPbf = isPbf;
        this.isEo18k = isEo18k;
        this.hasSock = hasSock;
        this.isKremniy = isKremniy;
    }

    public boolean isPbf() { return isPbf; }
    public boolean isPbfFilter() { return isPbf; }
    public boolean isEo18k() { return isEo18k; }
    public boolean hasSock() { return hasSock; }
    public boolean isKremniy() { return isKremniy; }

    public static boolean isUnsealed(ItemStack stack) {
        if (stack.getItem() instanceof GasFilterItem gf && (gf.isPbf || gf.isKremniy)) return true;
        return stack.hasTag() && stack.getTag().getBoolean("Unsealed");
    }

    public static int getPurity(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains("Purity")) return MAX_PURITY;
        return Math.max(0, stack.getTag().getInt("Purity"));
    }

    public static void setPurity(ItemStack stack, int purity) {
        stack.getOrCreateTag().putInt("Purity", Math.max(0, purity));
    }

    public static boolean isExpired(ItemStack stack) {
        return getPurity(stack) <= 0;
    }

    public static int getConditionStage(int purity, int maxPurity) {
        if (maxPurity <= 0 || purity <= 0) return 4;
        int pct = (purity * 100) / maxPurity;
        if (pct > 75) return 0;
        if (pct > 35) return 1;
        if (pct > 10) return 2;
        return 3;
    }

    public static Component getSmellDescription(int stage, boolean inMask) {
        return switch (stage) {
            case 0 -> Component.literal(inMask ? "Дышится легко, пахнет сухим углём." : "Запах сухого угля — фильтр свежий.").withStyle(ChatFormatting.GREEN);
            case 1 -> Component.literal(inMask ? "Лёгкий запах сырости в маске." : "Лёгкий запах сырости — фильтр ещё послужит.").withStyle(ChatFormatting.YELLOW);
            case 2 -> Component.literal(inMask ? "Резкий запах сырости и химии!" : "Резкий запах сырости — фильтр почти выработан!").withStyle(ChatFormatting.GOLD);
            case 3 -> Component.literal(inMask ? "Сильный запах гари и удушья — срочно смените фильтр!" : "Сильный запах удушья — фильтр на пределе!").withStyle(ChatFormatting.RED);
            default -> Component.literal(inMask ? "Фильтр полностью отравлен! Дышать невозможно!" : "Запах затхлости и удушья — фильтр отравлен!").withStyle(ChatFormatting.DARK_RED);
        };
    }
    @Override
    public int getUseDuration(ItemStack stack) {
        return 30;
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
                if (!isUnsealed(stack)) {
                    player.displayClientMessage(Component.literal("Пломба на месте — запаха нет, фильтр герметичен.").withStyle(ChatFormatting.GREEN), true);
                } else {
                    int stage = getConditionStage(getPurity(stack), MAX_PURITY);
                    player.displayClientMessage(getSmellDescription(stage, false), true);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        if (!isPbf && !isKremniy && !isUnsealed(stack)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!isPbf && !isKremniy && !isUnsealed(stack)) {
            CompoundTag tag = stack.getOrCreateTag();
            tag.putBoolean("Unsealed", true);
            if (!tag.contains("Purity")) tag.putInt("Purity", MAX_PURITY);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.9F, 0.65F);
            if (entity instanceof Player p && !level.isClientSide) {
                p.displayClientMessage(Component.literal("Вы сорвали резиновую пломбу с фильтра!").withStyle(ChatFormatting.YELLOW), true);
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (isKremniy) {
            tooltip.add(Component.literal("Щёчный сотовый фильтр для «Кремний-2БЛ»").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.literal("В правую щёку маски помещается до 8 таких фильтров!").withStyle(ChatFormatting.GREEN));
        } else if (isPbf) {
            tooltip.add(Component.literal("Щёчный фильтр для ПБФ «Хомяк» (поставляется без пломбы)").withStyle(ChatFormatting.GOLD));
        } else if (!isUnsealed(stack)) {
            tooltip.add(Component.literal("Запечатан (держите ПКМ, чтобы сорвать пломбу)").withStyle(ChatFormatting.RED));
        } else {
            tooltip.add(Component.literal("Пломба сорвана — готов к установке").withStyle(ChatFormatting.GREEN));
        }
        if (hasSock) {
            tooltip.add(Component.literal("Надет защитный носок (износ снижен в 2 раза)").withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.literal("Shift + ПКМ в руке — проверить состояние по запаху").withStyle(ChatFormatting.GRAY));
    }
}
