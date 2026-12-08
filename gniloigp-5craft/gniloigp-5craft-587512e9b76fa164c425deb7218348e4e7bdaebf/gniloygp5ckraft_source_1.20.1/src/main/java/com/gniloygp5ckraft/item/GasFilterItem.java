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
    public static final int MAX_PURITY = 1200;
    private final boolean pbfFilter;
    private final boolean eo18k;
    private final boolean sock;
    private final boolean kremniy;
    private final boolean sangur;
    private final int targetGasType; // -1 = любой газ, 0 = Хлор (зелёный), 1 = Слезоточивый (жёлтый), 2 = Зарин (белый)

    public GasFilterItem(Properties properties, boolean pbfFilter, boolean eo18k, boolean sock) {
        this(properties, pbfFilter, eo18k, sock, false, false, -1);
    }

    public GasFilterItem(Properties properties, boolean pbfFilter, boolean eo18k, boolean sock, boolean kremniy) {
        this(properties, pbfFilter, eo18k, sock, kremniy, false, -1);
    }

    public GasFilterItem(Properties properties, boolean pbfFilter, boolean eo18k, boolean sock, boolean kremniy, boolean sangur) {
        this(properties, pbfFilter, eo18k, sock, kremniy, sangur, -1);
    }

    public GasFilterItem(Properties properties, boolean pbfFilter, boolean eo18k, boolean sock, boolean kremniy, boolean sangur, int targetGasType) {
        super(properties.stacksTo(16));
        this.pbfFilter = pbfFilter;
        this.eo18k = eo18k;
        this.sock = sock;
        this.kremniy = kremniy;
        this.sangur = sangur;
        this.targetGasType = targetGasType;
    }

    public boolean isPbf() { return pbfFilter; }
    public boolean isPbfFilter() { return pbfFilter; }
    public boolean isEo18k() { return eo18k; }
    public boolean hasSock() { return sock; }
    public boolean isKremniy() { return kremniy; }
    public boolean isSangur() { return sangur; }
    public int getTargetGasType() { return targetGasType; }

    public int getMaxPurity() {
        if (sangur || targetGasType != -1) return MAX_PURITY * 2;
        return MAX_PURITY;
    }

    public static boolean isUnsealed(ItemStack stack) {
        if (stack.getItem() instanceof GasFilterItem gf && (gf.pbfFilter || gf.kremniy || gf.sangur)) return true;
        return stack.hasTag() && stack.getTag().getBoolean("Unsealed");
    }

    public static int getPurity(ItemStack stack) {
        int max = (stack.getItem() instanceof GasFilterItem gf) ? gf.getMaxPurity() : MAX_PURITY;
        if (!stack.hasTag() || !stack.getTag().contains("Purity")) return max;
        return Math.max(0, stack.getTag().getInt("Purity"));
    }

    public static void setPurity(ItemStack stack, int purity) {
        int max = (stack.getItem() instanceof GasFilterItem gf) ? gf.getMaxPurity() : MAX_PURITY;
        stack.getOrCreateTag().putInt("Purity", Math.max(0, Math.min(max, purity)));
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
                int pct = (getPurity(stack) * 100) / getMaxPurity();
                if (!isUnsealed(stack)) {
                    player.displayClientMessage(Component.literal("Заводская пробка на месте — фильтр герметичен.").withStyle(ChatFormatting.GREEN), true);
                } else if (pct > 50) {
                    player.displayClientMessage(Component.literal("Запах чистого активированного угля (ресурс " + pct + "%).").withStyle(ChatFormatting.GREEN), true);
                } else if (pct > 0) {
                    player.displayClientMessage(Component.literal("Слабый химический привкус (ресурс " + pct + "%).").withStyle(ChatFormatting.YELLOW), true);
                } else {
                    player.displayClientMessage(Component.literal("Воняет гарью и пробитой шихтой! Фильтр выработан!").withStyle(ChatFormatting.RED), true);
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
            tag.putInt("Purity", getMaxPurity());
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.9F, 0.7F);
            if (entity instanceof Player p && !level.isClientSide) {
                p.displayClientMessage(Component.literal("Вы сорвали заводскую пломбу с фильтра!").withStyle(ChatFormatting.YELLOW), true);
            }
        }
        return stack;
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void appendHoverText(ItemStack stack, @Nullable Level level, List tooltip, TooltipFlag flag) {
        int pct = (getPurity(stack) * 100) / getMaxPurity();
        if (!isUnsealed(stack)) {
            tooltip.add(Component.literal("Запечатан (удерживайте ПКМ, чтобы сорвать пломбу)").withStyle(ChatFormatting.RED));
        } else if (pct > 0) {
            tooltip.add(Component.literal("Вскрыт | Чистота шихты: " + pct + "%").withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.literal("ВЫРАБОТАН (0%) — замените фильтр!").withStyle(ChatFormatting.DARK_RED));
        }
        if (targetGasType == 0) {
            tooltip.add(Component.literal("Зелёная полоса (Марка K): защищает СТРОГО от ХЛОРА!").withStyle(ChatFormatting.GREEN));
        } else if (targetGasType == 1) {
            tooltip.add(Component.literal("Жёлтая полоса (Марка E): защищает СТРОГО от СЛЕЗОТОЧИВОГО газа!").withStyle(ChatFormatting.YELLOW));
        } else if (targetGasType == 2) {
            tooltip.add(Component.literal("Белая полоса (Марка B): защищает СТРОГО от ЗАРИНА!").withStyle(ChatFormatting.WHITE));
        } else if (sangur) {
            tooltip.add(Component.literal("Оранжевые соты: только для МБ-Т «Сангур-Е-2В» (ресурс ×2)").withStyle(ChatFormatting.GOLD));
        } else if (kremniy) {
            tooltip.add(Component.literal("Только для правой щёчной кассеты «Кремний-2БЛ»").withStyle(ChatFormatting.GOLD));
        } else if (pbfFilter) {
            tooltip.add(Component.literal("Щёчный фильтр для ПБФ «Хомяк»").withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.literal("Shift + ПКМ — проверить по запаху").withStyle(ChatFormatting.GRAY));
    }
}

