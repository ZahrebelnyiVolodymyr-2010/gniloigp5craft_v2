package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.GniloyGp5cKraft;
import com.gniloygp5ckraft.item.GasFilterItem;
import com.gniloygp5ckraft.item.GasMaskArmorItem;
import com.gniloygp5ckraft.item.OzkArmorItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemStackHandler;

@Mod.EventBusSubscriber(modid = GniloyGp5cKraft.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class GasMaskHudOverlay {
    private static boolean wasWearingMask = false;
    private static int lastStage = -99;
    private static int centerMessageTicks = 0;
    private static Component centerMessage = Component.empty();
    private static int breathTimer = 0;

    private static final SoundEvent RUBBER_EQUIP_SOUND = SoundEvent.createVariableRangeEvent(
            new ResourceLocation(GniloyGp5cKraft.MODID, "mask_equip"));

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            wasWearingMask = false;
            lastStage = -99;
            centerMessageTicks = 0;
            return;
        }

        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        boolean wearingNow = helmet.getItem() instanceof GasMaskArmorItem;

        if (wearingNow && !wasWearingMask) {
            player.playSound(RUBBER_EQUIP_SOUND, 1.0F, 1.0F);
            lastStage = -99;
        } else if (!wearingNow && wasWearingMask) {
            player.playSound(RUBBER_EQUIP_SOUND, 0.85F, 1.2F);
            lastStage = -99;
            centerMessageTicks = 0;
        }
        wasWearingMask = wearingNow;

        if (centerMessageTicks > 0) {
            centerMessageTicks--;
        }

        if (!wearingNow || !(helmet.getItem() instanceof GasMaskArmorItem gm)) {
            breathTimer = 0;
            return;
        }

        int currentStage = getMaskFilterStage(helmet, gm.getMaskType());

        if (currentStage != lastStage) {
            lastStage = currentStage;
            if (currentStage == -1) {
                centerMessage = Component.literal("Фильтр не установлен — дышать нечем!").withStyle(ChatFormatting.RED);
            } else {
                centerMessage = GasFilterItem.getSmellDescription(currentStage, true);
            }
            centerMessageTicks = 200;
        }

        if (currentStage == 1 || currentStage == 0) {
            breathTimer++;
            int interval = (currentStage == 0) ? 38 : 55;
            if (breathTimer >= interval) {
                breathTimer = 0;
                float pitch = (currentStage == 0) ? 0.62F : 0.78F;
                float volume = (currentStage == 0) ? 1.0F : 0.75F;
                player.playSound(SoundEvents.PLAYER_BREATH, volume, pitch);
            }
        } else {
            breathTimer = 0;
        }
    }

    private static int getMaskFilterStage(ItemStack helmet, int maskType) {
        if (!helmet.hasTag() || !helmet.getTag().contains("Filters")) return -1;
        ItemStackHandler handler = new ItemStackHandler(2);
        handler.deserializeNBT(helmet.getTag().getCompound("Filters"));

        int needed = (maskType == 0 || maskType == 2) ? 2 : 1;
        int totalPurity = 0;
        int foundCount = 0;

        for (int i = 0; i < needed; i++) {
            ItemStack f = handler.getStackInSlot(i);
            if (!f.isEmpty() && f.getItem() instanceof GasFilterItem) {
                totalPurity += GasFilterItem.getPurity(f);
                foundCount++;
            }
        }

        if (foundCount == 0) return -1;
        int maxTotal = GasFilterItem.MAX_PURITY * needed;
        return GasFilterItem.getConditionStage(totalPurity, maxTotal);
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) return;

        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        boolean isMask = helmet.getItem() instanceof GasMaskArmorItem;
        boolean isHoodOnly = helmet.getItem() instanceof OzkArmorItem;
        if (!isMask && !isHoodOnly) return;

        boolean hasHoodOnHead = isHoodOnly || (helmet.getItem() instanceof GasMaskArmorItem gmHood && gmHood.hasOzkHood());
        boolean fullOzkBody = (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof OzkArmorItem)
                && (player.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof OzkArmorItem)
                && (player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof OzkArmorItem);

        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        GuiGraphics graphics = event.getGuiGraphics();

        if (mc.options.getCameraType().isFirstPerson()) {
            if (isMask) {
                int layers = 14;
                int maxStepX = Math.max(14, screenW / 14);
                int maxStepY = Math.max(14, screenH / 12);

                for (int i = 0; i < layers; i++) {
                    float progress = 1.0F - ((float) i / layers);
                    int alpha = (int) (progress * progress * 155.0F);
                    int color = (alpha << 24) | 0x0C0D0E;

                    int x1 = (i * maxStepX) / layers;
                    int x2 = ((i + 1) * maxStepX) / layers;
                    int y1 = (i * maxStepY) / layers;
                    int y2 = ((i + 1) * maxStepY) / layers;

                    graphics.fill(x1, y1, screenW - x1, y2, color);
                    graphics.fill(x1, screenH - y2, screenW - x1, screenH - y1, color);
                    graphics.fill(x1, y2, x2, screenH - y2, color);
                    graphics.fill(screenW - x2, y2, screenW - x1, screenH - y2, color);
                }
            }

            if (hasHoodOnHead || (isMask && fullOzkBody)) {
                int hoodTopH = Math.max(18, screenH / 9);
                int hoodColor = 0xD8465A34;
                int hoodShadow = 0xE828341D;
                int hoodEdge = 0xF01C2414;

                graphics.fill(0, 0, screenW, hoodTopH, hoodColor);
                int sideSteps = 10;
                int sideW = screenW / 6;
                int extraDrop = screenH / 7;
                for (int s = 0; s < sideSteps; s++) {
                    int w = sideW - (s * sideW) / sideSteps;
                    int yStart = hoodTopH + (s * extraDrop) / sideSteps;
                    int yEnd = hoodTopH + ((s + 1) * extraDrop) / sideSteps;
                    graphics.fill(0, yStart, w, yEnd, hoodShadow);
                    graphics.fill(screenW - w, yStart, screenW, yEnd, hoodShadow);
                }
                graphics.fill(0, hoodTopH - 3, screenW, hoodTopH, hoodShadow);
                graphics.fill(0, hoodTopH, screenW, hoodTopH + 2, hoodEdge);
            }
        }

        if (isMask && centerMessageTicks > 0 && !centerMessage.getString().isEmpty()) {
            int alpha = centerMessageTicks < 20 ? Math.max(15, (centerMessageTicks * 255) / 20) : 255;
            int textWidth = mc.font.width(centerMessage);
            int x = (screenW - textWidth) / 2;
            int y = (screenH / 2) + 22;
            int color = (alpha << 24) | 0xFFFFFF;
            graphics.drawString(mc.font, centerMessage, x, y, color, true);
        }
    }
}
