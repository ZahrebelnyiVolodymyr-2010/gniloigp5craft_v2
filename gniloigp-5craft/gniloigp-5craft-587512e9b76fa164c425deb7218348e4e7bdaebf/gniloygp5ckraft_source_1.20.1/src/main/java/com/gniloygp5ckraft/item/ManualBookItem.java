package com.gniloygp5ckraft.item;

import com.gniloygp5ckraft.client.ManualBookScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ManualBookItem extends Item {
    private final int manualType;

    public ManualBookItem(Properties properties, int manualType) {
        super(properties.stacksTo(1));
        this.manualType = manualType;
    }

    public int getManualType() {
        return manualType;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(player, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    Minecraft.getInstance().setScreen(new ManualBookScreen(manualType)));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String sub = switch (manualType) {
            case 0 -> "Формуляр на ПБФ «Хомяк» и ПБФ «Хомяк 2»";
            case 1 -> "Паспорт и инструкция к ГП-5";
            case 2 -> "Наставление по противогазу ГП-4у";
            case 3 -> "Руководство по шлем-маске ШМС";
            case 4 -> "Формуляр к противогазу ПМГ «Нерехта»";
            case 5 -> "Секретный протокол НИИ «Пидор-Ас»: Кремний-2БЛ";
            case 6 -> "Секретный формуляр НИИ «Взрывной Пердак 2»: РП-6";
            case 7 -> "Секретный протокол НИИ «Тере-Бень»: МБ-Т «Сангур-Е-2В»";
            case 8 -> "Секретный протокол НИИ «Воздух»: ППМ-88";
            default -> "Секретный формуляр НИИ «Взрывной Пердак 3»: ИП-4";
        };
        tooltip.add(Component.literal(sub).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("ПКМ — открыть формуляр с картинками").withStyle(ChatFormatting.GRAY));
    }
}
