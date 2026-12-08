package com.gniloygp5ckraft.item;

import com.gniloygp5ckraft.blockentity.GasMaskCrateBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class UpgradeCardItem extends Item {
    private final int tier;

    public UpgradeCardItem(Properties properties) {
        this(properties, 1);
    }

    public UpgradeCardItem(Properties properties, int tier) {
        super(properties.stacksTo(1));
        this.tier = tier;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        if (level.getBlockEntity(pos) instanceof GasMaskCrateBlockEntity crate) {
            if (tier == 2 && (ctx.getPlayer() == null || !ctx.getPlayer().isShiftKeyDown())) {
                if (!level.isClientSide && ctx.getPlayer() != null) {
                    ctx.getPlayer().displayClientMessage(
                            Component.literal("Нажмите Shift + ПКМ по ящику для активации карточки Ур. 2!").withStyle(ChatFormatting.YELLOW),
                            true);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                if (tier == 2) {
                    crate.upgradeToSangur();
                    sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                            pos.getX() + 0.5, pos.getY() + 0.95, pos.getZ() + 0.5,
                            80, 0.55, 0.5, 0.55, 0.16);
                    sl.sendParticles(ParticleTypes.GLOW,
                            pos.getX() + 0.5, pos.getY() + 0.95, pos.getZ() + 0.5,
                            45, 0.45, 0.45, 0.45, 0.05);
                    level.playSound(null, pos, SoundEvents.TOTEM_USE, SoundSource.BLOCKS, 1.0F, 0.95F);
                    level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.25F);
                    if (ctx.getPlayer() != null) {
                        ctx.getPlayer().displayClientMessage(
                                Component.literal("✦ Ящик озарился золотистым свечением! Внутри комплект МБ-Т «Сангур-Е-2В»!").withStyle(ChatFormatting.GOLD),
                                true);
                        if (!ctx.getPlayer().getAbilities().instabuild) {
                            ctx.getItemInHand().shrink(1);
                        }
                    }
                } else {
                    crate.upgradeToKremniy();
                    sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                            pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5,
                            45, 0.45, 0.35, 0.45, 0.12);
                    sl.sendParticles(ParticleTypes.END_ROD,
                            pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5,
                            25, 0.35, 0.3, 0.35, 0.04);
                    level.playSound(null, pos, SoundEvents.TOTEM_USE, SoundSource.BLOCKS, 0.9F, 1.15F);
                    if (ctx.getPlayer() != null) {
                        ctx.getPlayer().displayClientMessage(
                                Component.literal("★ Ящик улучшен! Внутри комплект «Кремний-2БЛ»!").withStyle(ChatFormatting.GOLD),
                                true);
                        if (!ctx.getPlayer().getAbilities().instabuild) {
                            ctx.getItemInHand().shrink(1);
                        }
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(ctx);
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void appendHoverText(ItemStack stack, @Nullable Level level, List tooltip, TooltipFlag flag) {
        if (tier == 2) {
            tooltip.add(Component.literal("Секретный пропуск НИИ «Тере-Бень» (Ур. 2)").withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.literal("Shift + ПКМ по ящику — золотое свечение и комплект МБ-Т «Сангур-Е-2В»").withStyle(ChatFormatting.GOLD));
        } else {
            tooltip.add(Component.literal("Спец-пропуск НИИ «Пидор-Ас» (Ур. 1)").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.literal("ПКМ по любому ящику — золотое улучшение до «Кремний-2БЛ»").withStyle(ChatFormatting.GRAY));
        }
    }
}
