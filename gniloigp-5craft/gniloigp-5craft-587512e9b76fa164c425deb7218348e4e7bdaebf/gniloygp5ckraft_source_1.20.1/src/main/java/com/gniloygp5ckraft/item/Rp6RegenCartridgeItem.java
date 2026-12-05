package com.gniloygp5ckraft.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Rp6RegenCartridgeItem extends GasFilterItem {
    public static final int OXYGEN_DURATION = 9600;

    public Rp6RegenCartridgeItem(Properties properties) {
        super(properties, false, false, false, false);
    }

    public static boolean isPunched(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("Rp6Unsealed");
    }

    public static boolean isActivated(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("Rp6Active");
    }

    public static int getOxygenLeft(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains("Rp6Oxygen")) return OXYGEN_DURATION;
        return Math.max(0, stack.getTag().getInt("Rp6Oxygen"));
    }

    public static void setOxygenLeft(ItemStack stack, int ticks) {
        stack.getOrCreateTag().putInt("Rp6Oxygen", Math.max(0, ticks));
    }

    public static boolean isWaterBomb(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("Rp6WaterBomb");
    }

    public static int getBombTimer(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains("Rp6BombTimer")) return 0;
        return Math.max(0, stack.getTag().getInt("Rp6BombTimer"));
    }

    public static void explodeRp6(Level level, double x, double y, double z) {
        if (level.isClientSide) return;
        BlockPos feetPos = BlockPos.containing(x, y - 0.2D, z);
        if (!level.isEmptyBlock(feetPos) && level.getBlockState(feetPos).getDestroySpeed(level, feetPos) >= 0.0F) {
            level.destroyBlock(feetPos, true);
        }
        level.explode(null, x, y + 0.1D, z, 1.1F, false, Level.ExplosionInteraction.NONE);
        if (level instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.4D, z, 30, 0.4D, 0.3D, 0.4D, 0.05D);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        if (isWaterBomb(stack)) return 14;
        return 28;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }
    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public InteractionResultHolder use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (isWaterBomb(stack)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        if (isPunched(stack)) {
            BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            if (hit.getType() == HitResult.Type.BLOCK && level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
                if (!level.isClientSide) {
                    CompoundTag tag = stack.getOrCreateTag();
                    tag.putBoolean("Rp6WaterBomb", true);
                    int timer = 1800 + level.random.nextInt(1801);
                    tag.putInt("Rp6BombTimer", timer);
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 1.0F, 1.1F);
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.85F, 1.4F);
                    player.displayClientMessage(Component.literal("В РП-6 попала вода! Началась бурная реакция...").withStyle(ChatFormatting.RED), true);
                }
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
            }
        }

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                if (!isPunched(stack)) {
                    player.displayClientMessage(Component.literal("Пломба цела — патрон герметичен.").withStyle(ChatFormatting.GREEN), true);
                } else if (!isActivated(stack)) {
                    player.displayClientMessage(Component.literal("Пломба сорвана, пусковой брикет ждёт активации.").withStyle(ChatFormatting.YELLOW), true);
                } else {
                    int sec = getOxygenLeft(stack) / 20;
                    player.displayClientMessage(Component.literal("Реакция идёт! Осталось кислорода: " + (sec / 60) + " мин " + (sec % 60) + " сек.").withStyle(ChatFormatting.AQUA), true);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        if (!isPunched(stack) || !isActivated(stack)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        return InteractionResultHolder.pass(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        CompoundTag tag = stack.getOrCreateTag();

        if (isWaterBomb(stack)) {
            int cur = getBombTimer(stack);
            int next = Math.max(20, cur - 200);
            tag.putInt("Rp6BombTimer", next);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7F, 1.65F);
            if (entity instanceof Player p && !level.isClientSide) {
                p.displayClientMessage(Component.literal("Вы встряхнули РП-6! Реакция ускорилась на 10 сек!").withStyle(ChatFormatting.GOLD), true);
            }
            return stack;
        }

        if (!isPunched(stack)) {
            tag.putBoolean("Rp6Unsealed", true);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.9F, 0.65F);
            if (entity instanceof Player p && !level.isClientSide) {
                p.displayClientMessage(Component.literal("Вы сорвали пломбу с РП-6! Удерживайте ПКМ ещё раз для пуска.").withStyle(ChatFormatting.YELLOW), true);
            }
            return stack;
        }

        if (!isActivated(stack)) {
            tag.putBoolean("Rp6Active", true);
            tag.putInt("Rp6Oxygen", OXYGEN_DURATION);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 0.85F);
            if (entity instanceof Player p && !level.isClientSide) {
                p.displayClientMessage(Component.literal("Пусковой брикет РП-6 сработал! Шипит кислород (8 мин)!").withStyle(ChatFormatting.GREEN), true);
            }
        }
        return stack;
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        if (isWaterBomb(stack) && entity instanceof Player player && !player.level().isClientSide) {
            ItemStack thrown = stack.split(1);
            ItemEntity drop = new ItemEntity(player.level(), player.getX(), player.getEyeY() - 0.2D, player.getZ(), thrown);
            drop.setDeltaMovement(player.getLookAngle().scale(0.65D));
            drop.setPickUpDelay(35);
            player.level().addFreshEntity(drop);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.8F, 0.8F);
            return true;
        }
        return super.onEntitySwing(stack, entity);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide) return;
        if (isWaterBomb(stack)) {
            int t = getBombTimer(stack) - 1;
            if (t <= 0) {
                stack.shrink(1);
                explodeRp6(level, entity.getX(), entity.getY(), entity.getZ());
            } else {
                stack.getOrCreateTag().putInt("Rp6BombTimer", t);
                if (t % 20 == 0) {
                    level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                            SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.25F, 1.5F);
                }
            }
        } else if (isActivated(stack)) {
            int ox = getOxygenLeft(stack);
            if (ox != 0) setOxygenLeft(stack, ox - 1);
        }
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        Level level = entity.level();
        if (!level.isClientSide) {
            if (!isWaterBomb(stack) && isPunched(stack) && entity.isInWater()) {
                CompoundTag tag = stack.getOrCreateTag();
                tag.putBoolean("Rp6WaterBomb", true);
                tag.putInt("Rp6BombTimer", 1800 + level.random.nextInt(1801));
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                        SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.9F, 1.4F);
            }
            if (isWaterBomb(stack)) {
                int t = getBombTimer(stack) - 1;
                if (t <= 0) {
                    double ex = entity.getX(), ey = entity.getY(), ez = entity.getZ();
                    entity.discard();
                    explodeRp6(level, ex, ey, ez);
                    return true;
                } else {
                    stack.getOrCreateTag().putInt("Rp6BombTimer", t);
                    if (t % 15 == 0 && level instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.SMOKE, entity.getX(), entity.getY() + 0.25D, entity.getZ(), 3, 0.1D, 0.1D, 0.1D, 0.01D);
                    }
                }
            }
        }
        return super.onEntityItemUpdate(stack, entity);
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void appendHoverText(ItemStack stack, @Nullable Level level, List tooltip, TooltipFlag flag) {
        if (isWaterBomb(stack)) {
            tooltip.add(Component.literal("ВНИМАНИЕ: ПОПАЛА ВОДА! Реакция необратима!").withStyle(ChatFormatting.RED));
            tooltip.add(Component.literal("Удерживайте ПКМ — встряхнуть (-10 сек) | ЛКМ — швырнуть").withStyle(ChatFormatting.GOLD));
            return;
        }
        if (!isPunched(stack)) {
            tooltip.add(Component.literal("1. Удерживайте ПКМ — сорвать пломбу").withStyle(ChatFormatting.RED));
        } else if (!isActivated(stack)) {
            tooltip.add(Component.literal("2. Удерживайте ПКМ ещё раз — пуск брикета").withStyle(ChatFormatting.YELLOW));
        } else {
            int sec = getOxygenLeft(stack) / 20;
            tooltip.add(Component.literal("АКТИВЕН: кислород на " + (sec / 60) + " мин " + (sec % 60) + " сек").withStyle(ChatFormatting.GREEN));
        }
        tooltip.add(Component.literal("Крепится к гофротрубке ГП-4у (акваланг 8 мин, затем удушье!)").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("ПКМ вскрытым РП-6 по воде — бомба замедленного действия").withStyle(ChatFormatting.GRAY));
    }
}

