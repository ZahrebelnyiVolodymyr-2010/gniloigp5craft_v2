package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.menu.Ai2MedkitMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class Ai2MedkitScreen extends AbstractContainerScreen<Ai2MedkitMenu> {
    private static final ResourceLocation CHEST_TEX =
            new ResourceLocation("minecraft", "textures/gui/container/generic_54.png");

    public Ai2MedkitScreen(Ai2MedkitMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 150;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(CHEST_TEX, x, y, 0, 0, this.imageWidth, 54);
        graphics.blit(CHEST_TEX, x, y + 54, 0, 126, this.imageWidth, 96);
        graphics.fill(x + 7, y + 17, x + 43, y + 54, 0xFFC6C6C6);
        graphics.fill(x + 133, y + 17, x + 169, y + 54, 0xFFC6C6C6);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
