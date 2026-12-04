package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.menu.CrateLockMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

public class CrateLockScreen extends AbstractContainerScreen<CrateLockMenu> {
    private final boolean[] latchOpen = new boolean[]{false, false};

    public CrateLockScreen(CrateLockMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 220;
        this.imageHeight = 140;
    }

    private int[] getLatchRect(int idx) {
        int x = this.leftPos;
        int y = this.topPos;
        return idx == 0 ? new int[]{x + 42, y + 36, 30, 56} : new int[]{x + 148, y + 36, 30, 56};
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < 2; i++) {
                if (latchOpen[i]) continue;
                int[] r = getLatchRect(i);
                if (mouseX >= r[0] && mouseX <= r[0] + r[2] && mouseY >= r[1] && mouseY <= r[1] + r[3]) {
                    latchOpen[i] = true;
                    if (this.minecraft != null && this.minecraft.player != null) {
                        this.minecraft.player.playSound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 1.35F);
                    }
                    if (latchOpen[0] && latchOpen[1] && this.minecraft != null && this.minecraft.gameMode != null) {
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 1);
                        this.onClose();
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // Светлое сосновое дерево как на фото ящика
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF6B5335);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFD9BE8A);
        g.fill(x + 3, y + 48, x + imageWidth - 3, y + 52, 0xFF7D623E);
        g.fill(x + 3, y + 92, x + imageWidth - 3, y + 94, 0xFFB89B68);

        // Вертикальные деревянные планки
        g.fill(x + 47, y + 3, x + 67, y + imageHeight - 3, 0xFFC8AB74);
        g.fill(x + 153, y + 3, x + 173, y + imageHeight - 3, 0xFFC8AB74);

        // Трафарет посередине
        g.drawCenteredString(this.font, "↑↑  [ ]  ☂", x + imageWidth / 2, y + 66, 0xFF2B2620);
        g.drawCenteredString(this.font, "Отстегните обе металлические застёжки", x + imageWidth / 2, y + 14, 0xFF2B2216);

        // Две стальные застёжки-замки
        for (int i = 0; i < 2; i++) {
            int[] r = getLatchRect(i);
            boolean hover = mouseX >= r[0] && mouseX <= r[0] + r[2] && mouseY >= r[1] && mouseY <= r[1] + r[3];
            boolean open = latchOpen[i];

            g.fill(r[0] + 5, r[1], r[0] + 25, r[1] + 15, 0xFF5A6870);
            g.fill(r[0] + 5, r[1] + 22, r[0] + 25, r[1] + 54, hover && !open ? 0xFF7B8E99 : 0xFF5A6870);

            int loopY = open ? (r[1] - 6) : (r[1] + 12);
            g.fill(r[0] + 3, loopY, r[0] + 27, loopY + 3, 0xFF8FA2AD);
            g.fill(r[0] + 3, loopY, r[0] + 6, loopY + 14, 0xFF8FA2AD);
            g.fill(r[0] + 24, loopY, r[0] + 27, loopY + 14, 0xFF8FA2AD);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
    }
}
