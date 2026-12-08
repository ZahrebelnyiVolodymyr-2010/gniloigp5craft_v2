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

    private final boolean pbfFilter;
    private final boolean eo18k;
    private final boolean sock;
    private final boolean kremniy;
    private final boolean sangur;

    public GasFilterItem(Properties properties, boolean pbfFilter, boolean eo18k, boolean sock) {
        this(properties, pbfFilter, eo18k, sock, false, false);
    }

    public GasFilterItem(Properties properties, boolean pbfFilter, boolean eo18k, boolean sock, boolean kremniy) {
        this(properties, pbfFilter, eo18k, sock, kremniy, false);
    }

    public GasFilterItem(Properties properties, boolean pbfFilter, boolean eo18k, boolean sock, boolean kremniy, boolean sangur) {
        super(properties.stacksTo(16));
        this.pbfFilter = pbfFilter;
        this.eo18k = eo18k;
        this.sock = sock;
        this.kremniy = kremniy;
        this.sangur = sangur;
    }

    public boolean isPbf() { return pbfFilter; }
    public boolean isPbfFilter() { return pbfFilter; }
    public boolean isEo18k() { return eo18k; }
    public boolean hasSock() { return sock; }
    public boolean isKremniy() { return kremniy; }
    public boolean isSangur() { return sangur; }

    public int getMaxPurity() {
        return sangur ? (MAX_PURITY * 2) : MAX_PURITY;
    }

    public static boolean isUnsealed(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("Unsealed");
    }

    public static int getPurity(ItemStack stack) {
        int max = (stack.getItem() instanceof GasFilterItem gf) ? gf.getMaxPurity() : MAX_PURITY;
        if (!stack.hasTag() || !stack.getTag().contains("Purity")) return max;
        return Math.max(0, Math.min(max, stack.getTag().getInt("Purity")));
    }

    public static void setPurity(ItemStack stack, int value) {
        int max = (stack.getItem() instanceof GasFilterItem gf) ? gf.getMaxPurity() : MAX_PURITY;
        stack.getOrCreateTag().putInt("Purity", Math.max(0, Math.min(max, value)));
    }

    public static boolean isExpired(ItemStack stack) {
        return isUnsealed(stack) && getPurity(stack) <= 0;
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
    @SuppressWarnings({"rawtypes", "unchecked"})
    public InteractionResultHolder use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                int max = getMaxPurity();
                int pct = (getPurity(stack) * 100) / max;
                String msg = !isUnsealed(stack) ? "Пломба цела — фильтр герметичен."
                        : (pct == 0 ? "Запах гари и сырости! Фильтр полностью выработан."
                        : "Фильтр вскрыт. Остаток ресурса: " + pct + "%");
                player.displayClientMessage(Component.literal(msg).withStyle(ChatFormatting.YELLOW), true);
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
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.85F, 0.7F);
            if (entity instanceof Player p && !level.isClientSide) {
                p.displayClientMessage(Component.literal("Вы сорвали пломбу и заглушку с фильтра!").withStyle(ChatFormatting.GREEN), true);
            }
        }
        return stack;
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void appendHoverText(ItemStack stack, @Nullable Level level, List tooltip, TooltipFlag flag) {
        int max = getMaxPurity();
        int pct = (getPurity(stack) * 100) / max;
        if (!isUnsealed(stack)) {
            tooltip.add(Component.literal("Пломба: ЦЕЛА (удерживайте ПКМ для вскрытия)").withStyle(ChatFormatting.RED));
        } else if (pct == 0) {
            tooltip.add(Component.literal("Состояние: ВЫРАБОТАН (0%)").withStyle(ChatFormatting.DARK_RED));
        } else {
            tooltip.add(Component.literal("Состояние: Вскрыт (" + pct + "%)").withStyle(ChatFormatting.GREEN));
        }
        if (sangur) {
            tooltip.add(Component.literal("Оранжевые соты: для МБ-Т «Сангур-Е-2В» (ресурс ×2)").withStyle(ChatFormatting.GOLD));
        } else if (kremniy) {
            tooltip.add(Component.literal("Щёчный модуль для кассеты «Кремний-2БЛ»").withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.literal("Shift + ПКМ — проверить по запаху").withStyle(ChatFormatting.GRAY));
    }
}

