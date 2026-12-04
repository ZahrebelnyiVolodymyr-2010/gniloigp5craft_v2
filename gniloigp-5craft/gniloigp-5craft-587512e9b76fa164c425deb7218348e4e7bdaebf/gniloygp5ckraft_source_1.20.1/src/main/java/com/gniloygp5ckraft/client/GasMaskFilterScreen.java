package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.menu.GasMaskFilterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GasMaskFilterScreen extends AbstractContainerScreen<GasMaskFilterMenu> {
    private static final ResourceLocation CHEST_TEX =
            new ResourceLocation("minecraft", "textures/gui/container/generic_54.png");

    public GasMaskFilterScreen(GasMaskFilterMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 148;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(CHEST_TEX, x, y, 0, 0, this.imageWidth, 52);
        graphics.blit(CHEST_TEX, x, y + 52, 0, 126, this.imageWidth, 96);
        graphics.fill(x + 7, y + 17, x + 169, y + 50, 0xFFC6C6C6);

        if (this.menu.getSlotCount() == 1) {
            graphics.blit(CHEST_TEX, x + 79, y + 25, 7, 17, 18, 18);
        } else {
            graphics.blit(CHEST_TEX, x + 61, y + 25, 7, 17, 18, 18);
            graphics.blit(CHEST_TEX, x + 97, y + 25, 7, 17, 18, 18);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
