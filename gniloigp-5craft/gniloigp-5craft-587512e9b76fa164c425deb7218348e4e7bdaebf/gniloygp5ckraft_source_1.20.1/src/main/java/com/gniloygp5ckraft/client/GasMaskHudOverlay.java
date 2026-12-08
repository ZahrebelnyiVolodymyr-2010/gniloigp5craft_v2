package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.item.GasFilterItem;
import com.gniloygp5ckraft.item.GasMaskArmorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.List;

public class GasMaskHudOverlay {
    public static final IGuiOverlay OVERLAY = GasMaskHudOverlay::renderHud;

    public static void renderHud(ForgeGui gui, GuiGraphics g, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) return;

        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(head.getItem() instanceof GasMaskArmorItem mask)) return;

        int edge = mask.isPpm88() ? 10 : 28;
        g.fill(0, 0, screenWidth, edge, 0x55000000);
        g.fill(0, screenHeight - edge, screenWidth, screenHeight, 0x55000000);
        g.fill(0, edge, edge, screenHeight - edge, 0x55000000);
        g.fill(screenWidth - edge, edge, screenWidth, screenHeight - edge, 0x55000000);

        List<ItemStack> filters = GasMaskArmorItem.getInstalledFilters(head);
        int x = 10;
        int y = screenHeight - 36;

        if (filters.isEmpty()) {
            g.drawString(mc.font, "Фильтр не установлен!", x, y + 8, 0xFFFF5555, true);
        } else {
            int totalPurity = 0;
            int maxTotal = 0;
            for (ItemStack f : filters) {
                totalPurity += GasFilterItem.getPurity(f);
                maxTotal += (f.getItem() instanceof GasFilterItem gf) ? gf.getMaxPurity() : GasFilterItem.MAX_PURITY;
            }
            int pct = (maxTotal > 0) ? (totalPurity * 100) / maxTotal : 0;
            int barCol = (pct > 50) ? 0xFF44DD55 : (pct > 20 ? 0xFFFFCC33 : 0xFFFF4444);

            String label = mask.isKremniy()
                    ? "Кремний-2БЛ (" + filters.size() + "/8): " + pct + "%"
                    : "Фильтр: " + pct + "%";
            g.drawString(mc.font, label, x, y, 0xFFFFFFFF, true);
            g.fill(x, y + 11, x + 102, y + 19, 0xAA000000);
            g.fill(x + 1, y + 12, x + 1 + pct, y + 18, barCol);
        }
    }
}
