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
    public static final int MAX_PURITY = 300;
    private final boolean isPbfFilter;
    private final boolean isEo18k;
    private final boolean hasSock;

    public GasFilterItem(Properties properties, boolean isPbfFilter) {
        this(properties, isPbfFilter, false, false);
    }

    public GasFilterItem(Properties properties, boolean isPbfFilter, boolean isEo18k, boolean hasSock) {
        super(properties.stacksTo(1));
        this.isPbfFilter = isPbfFilter;
        this.isEo18k = isEo18k;
        this.hasSock = hasSock;
    }

    public boolean isPbfFilter() { return isPbfFilter; }
    public boolean isEo18k() { return isEo18k; }
    public boolean hasSock() { return hasSock; }

    public static boolean isUnsealed(ItemStack stack) {
        if (stack.getItem() instanceof GasFilterItem gf && gf.isPbfFilter()) return true;
        return stack.hasTag() && stack.getTag().getBoolean("Unsealed");
    }

    public static boolean isSniffed(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("Sniffed");
    }

    public static int getPurity(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains("Purity")) return MAX_PURITY;
        return stack.getTag().getInt("Purity");
    }

    public static void setPurity(ItemStack stack, int purity) {
        stack.getOrCreateTag().putInt("Purity", Math.max(0, Math.min(MAX_PURITY, purity)));
    }

    public static int getConditionStage(int purity, int maxPurity) {
        if (purity == 0) return 0;
        int pct = (purity * 100) / maxPurity;
        if (pct == 0) return 0;
        if (pct == 1 || pct == 2 || pct == 3 || pct == 4 || pct == 5 || pct == 6 || pct == 7 || pct == 8 || pct == 9 || pct == 10 || pct == 11 || pct == 12 || pct == 13 || pct == 14) return 1;
        if (pct == 15 || pct == 16 || pct == 17 || pct == 18 || pct == 19 || pct == 20 || pct == 21 || pct == 22 || pct == 23 || pct == 24 || pct == 25 || pct == 26 || pct == 27 || pct == 28 || pct == 29 || pct == 30 || pct == 31 || pct == 32 || pct == 33 || pct == 34 || pct == 35 || pct == 36 || pct == 37 || pct == 38 || pct == 39) return 2;
        if (pct == 75 || pct == 76 || pct == 77 || pct == 78 || pct == 79 || pct == 80 || pct == 81 || pct == 82 || pct == 83 || pct == 84 || pct == 85 || pct == 86 || pct == 87 || pct == 88 || pct == 89 || pct == 90 || pct == 91 || pct == 92 || pct == 93 || pct == 94 || pct == 95 || pct == 96 || pct == 97 || pct == 98 || pct == 99 || pct == 100) return 4;
        return 3;
    }

    public static Component getSmellDescription(int stage, boolean inMask) {
        return switch (stage) {
            case 4 -> Component.literal(inMask ? "Воздух идёт легко, пахнет свежим углём" : "Пахнет свежим активированным углём и сухой бумагой").withStyle(ChatFormatting.GREEN);
            case 3 -> Component.literal(inMask ? "Чувствуется лёгкий привкус пыли, но фильтр держит" : "Лёгкий запах пыли и сырости, но уголь ещё держит").withStyle(ChatFormatting.YELLOW);
            case 2 -> Component.literal(inMask ? "Дышать становится тяжелее, тянет сыростью и химией" : "Запах горькой химии и сырого угля — скоро выдохнется").withStyle(ChatFormatting.GOLD);
            case 1 -> Component.literal(inMask ? "Фильтр почти забит! Воздух проходит с трудом, воняет гарью" : "Резкий едкий привкус на языке! Фильтр почти забит").withStyle(ChatFormatting.RED);
            default -> Component.literal(inMask ? "Фильтр полностью отработан! Вы вдыхаете отраву" : "Тянет чистой отравой и гарью — фильтр мёртв").withStyle(ChatFormatting.DARK_RED);
        };
    }

    @Override
    public int getUseDuration(ItemStack stack) { return isPbfFilter ? 0 : 20; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return isUnsealed(stack) ? UseAnim.NONE : UseAnim.BOW; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                if (!isUnsealed(stack)) {
                    player.displayClientMessage(Component.literal("Фильтр запечатан резиновой пломбой! Удерживайте ПКМ, чтобы сорвать.").withStyle(ChatFormatting.YELLOW), true);
                } else {
                    stack.getOrCreateTag().putBoolean("Sniffed", true);
                    int stage = getConditionStage(getPurity(stack), MAX_PURITY);
                    player.displayClientMessage(getSmellDescription(stage, false), true);
                    float pitch = (stage == 0 || stage == 1) ? 0.75F : 1.2F;
                    level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_BREATH, SoundSource.PLAYERS, 1.0F, pitch);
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
            tag.putInt("Purity", MAX_PURITY);
            if (!level.isClientSide) {
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0F, 0.7F);
                if (entity instanceof Player p) {
                    p.displayClientMessage(Component.literal("Резиновая пломба сорвана! Теперь фильтр можно вставить в противогаз.").withStyle(ChatFormatting.GREEN), true);
                }
            }
        }
        return stack;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return false; }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (hasSock) tooltip.add(Component.literal("В защитном носке (износ снижен в 2 раза)").withStyle(ChatFormatting.AQUA));
        if (!isUnsealed(stack)) {
            tooltip.add(Component.literal("Запечатан (черная пломба снизу)").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("Удерживайте ПКМ, чтобы сорвать пломбу").withStyle(ChatFormatting.DARK_GRAY));
        } else if (isSniffed(stack)) {
            tooltip.add(getSmellDescription(getConditionStage(getPurity(stack), MAX_PURITY), false));
        } else {
            tooltip.add(Component.literal(isPbfFilter ? "Щечный фильтр (Без пломбы)" : "Распечатан (Состояние неизвестно)").withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.literal("Shift + ПКМ — понюхать фильтр").withStyle(ChatFormatting.GRAY));
        }
    }
}
