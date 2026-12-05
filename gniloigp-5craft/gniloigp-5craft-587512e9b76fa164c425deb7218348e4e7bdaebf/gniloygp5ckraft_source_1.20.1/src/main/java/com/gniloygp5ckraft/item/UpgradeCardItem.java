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
    public UpgradeCardItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        if (level.getBlockEntity(pos) instanceof GasMaskCrateBlockEntity crate) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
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
                            Component.literal("★ Ящик улучшен! Внутри появились комплекты «Кремний-2БЛ»!").withStyle(ChatFormatting.GOLD),
                            true);
                    if (!ctx.getPlayer().getAbilities().instabuild) {
                        ctx.getItemInHand().shrink(1);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(ctx);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Спец-пропуск НИИ «Пидор-Ас»").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("ПКМ по любому ящику — золотое улучшение до «Кремний-2БЛ»").withStyle(ChatFormatting.GRAY));
    }
}
