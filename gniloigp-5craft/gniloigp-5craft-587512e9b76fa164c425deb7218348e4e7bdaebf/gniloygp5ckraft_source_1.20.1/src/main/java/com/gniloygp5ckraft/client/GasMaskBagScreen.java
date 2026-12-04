package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.item.GasMaskBagItem;
import com.gniloygp5ckraft.menu.GasMaskBagMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

public class GasMaskBagScreen extends AbstractContainerScreen<GasMaskBagMenu> {
    private final int bagType;
    private final boolean[] unfastened = new boolean[]{false, false};

    public GasMaskBagScreen(GasMaskBagMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.bagType = (menu.getBagStack().getItem() instanceof GasMaskBagItem b) ? b.getBagType() : 0;
    }

    private int getFastenerCount() {
        return (bagType == 0 || bagType == 3) ? 1 : 2;
    }

    private int[] getFastenerRect(int idx) {
        int x = this.leftPos;
        int y = this.topPos;
        if (bagType == 0) {
            // 1 белая пуговица по центру клапана ГП-4у
            return new int[]{x + 76, y + 86, 24, 24};
        } else if (bagType == 3) {
            // Ремешок с металлической пряжкой у ШМС
            return new int[]{x + 72, y + 78, 32, 36};
        } else if (bagType == 1) {
            // 2 черные пуговицы на хлястиках у ГП-5
            return idx == 0 ? new int[]{x + 50, y + 54, 24, 24} : new int[]{x + 102, y + 54, 24, 24};
        } else {
            // 2 турникетные металлические кнопки у Нерехты и ПБФ Хомяк
            return idx == 0 ? new int[]{x + 48, y + 66, 26, 26} : new int[]{x + 102, y + 66, 26, 26};
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!this.menu.isUnlocked() && button == 0) {
            int count = getFastenerCount();
            for (int i = 0; i < count; i++) {
                if (unfastened[i]) continue;
                int[] r = getFastenerRect(i);
                if (mouseX >= r[0] && mouseX <= r[0] + r[2] && mouseY >= r[1] && mouseY <= r[1] + r[3]) {
                    unfastened[i] = true;
                    if (this.minecraft != null && this.minecraft.player != null) {
                        float pitch = (bagType == 2 || bagType == 4 || bagType == 3) ? 1.55F : 1.15F;
                        this.minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, pitch);
                    }
                    boolean allOpen = true;
                    for (int j = 0; j < count; j++) {
                        if (!unfastened[j]) allOpen = false;
                    }
                    if (allOpen) {
                        this.menu.setUnlocked(true);
                        if (this.minecraft != null && this.minecraft.player != null) {
                            this.minecraft.player.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, 1.0F, 1.1F);
                        }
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

        if (this.menu.isUnlocked()) {
            // Открытый инвентарь сумки
            g.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
            g.fill(x + 2, y + 2, x + imageWidth - 2, y + 74, 0xFF5D5B47);
            g.drawString(this.font, this.title, x + 8, y + 8, 0xFFEFE8D0, true);
            g.drawString(this.font, this.playerInventoryTitle, x + 8, y + 73, 0xFF404040, false);

            for (int i = 0; i < 5; i++) {
                int sx = x + 43 + i * 18;
                int sy = y + 35;
                g.fill(sx, sy, sx + 18, sy + 18, 0xFF373737);
                g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
            }
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 9; col++) {
                    int sx = x + 7 + col * 18;
                    int sy = y + 83 + row * 18;
                    g.fill(sx, sy, sx + 18, sy + 18, 0xFF373737);
                    g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
                }
            }
            for (int col = 0; col < 9; col++) {
                int sx = x + 7 + col * 18;
                int sy = y + 141;
                g.fill(sx, sy, sx + 18, sy + 18, 0xFF373737);
                g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
            }
            return;
        }

        // === МИНИ-ИГРА: ЗАКРЫТАЯ СУМКА С ЗАСТЁЖКАМИ ===
        int bodyCol = switch (bagType) {
            case 0 -> 0xFFA29782; // Бежево-серый брезент ГП-4у
            case 1 -> 0xFF7B6B38; // Оливково-коричневый ГП-5
            case 2 -> 0xFF4E6340; // Темно-зеленая Нерехта
            case 3 -> 0xFF968754; // Хаки ШМС
            default -> 0xFF6B7752; // Защитно-зеленый ПБФ Хомяк
        };
        int flapCol = switch (bagType) {
            case 0 -> 0xFFB5AA94;
            case 1 -> 0xFF8C7B44;
            case 2 -> 0xFF5D754D;
            case 3 -> 0xFFA89862;
            default -> 0xFF7B8860;
        };

        // Корпус сумки
        g.fill(x + 18, y + 14, x + 158, y + 152, 0xFF282620);
        g.fill(x + 20, y + 16, x + 156, y + 150, bodyCol);

        // Клапан сумки
        int flapBottom = (bagType == 0 || bagType == 3) ? (y + 94) : (y + 72);
        g.fill(x + 20, y + 16, x + 156, flapBottom, flapCol);
        g.fill(x + 20, flapBottom, x + 156, flapBottom + 3, 0xFF2E2C24);

        String hint = switch (bagType) {
            case 0 -> "Нажмите на пуговицу, чтобы расстегнуть";
            case 3 -> "Нажмите на пряжку ремешка, чтобы открыть";
            case 1 -> "Расстегните обе пуговицы";
            default -> "Поверните обе турникетные кнопки";
        };
        g.drawCenteredString(this.font, hint, x + imageWidth / 2, y + 24, 0xFFFFF5D0);

        int count = getFastenerCount();
        for (int i = 0; i < count; i++) {
            int[] r = getFastenerRect(i);
            boolean hover = mouseX >= r[0] && mouseX <= r[0] + r[2] && mouseY >= r[1] && mouseY <= r[1] + r[3];
            boolean open = unfastened[i];

            if (bagType == 0) {
                // Хлястик + большая белая пуговица ГП-4у
                g.fill(r[0] + 7, y + 80, r[0] + 17, open ? (y + 88) : (r[1] + 14), 0xFF8F846E);
                g.fill(r[0] + 2, r[1] + 2, r[0] + r[2] - 2, r[1] + r[3] - 2, hover && !open ? 0xFFFFFFFF : 0xFFE6E2D8);
                g.fill(r[0] + 8, r[1] + 10, r[0] + 10, r[1] + 14, 0xFF555555);
                g.fill(r[0] + 14, r[1] + 10, r[0] + 16, r[1] + 14, 0xFF555555);
            } else if (bagType == 1) {
                // Хлястики + черные пуговицы ГП-5
                g.fill(r[0] + 4, y + 40, r[0] + 20, open ? (y + 52) : (r[1] + 16), 0xFF9C8D52);
                g.fill(r[0] + 2, r[1] + 2, r[0] + r[2] - 2, r[1] + r[3] - 2, hover && !open ? 0xFF505458 : 0xFF202224);
                g.fill(r[0] + 7, r[1] + 7, r[0] + r[2] - 7, r[1] + r[3] - 7, 0xFF383C40);
            } else if (bagType == 3) {
                // Черный ремешок с белой металлической пряжкой ШМС
                g.fill(r[0] + 10, y + 72, r[0] + 22, open ? (y + 84) : (r[1] + 34), 0xFF1A1A1C);
                int by = open ? (r[1] - 4) : (r[1] + 8);
                g.fill(r[0] + 5, by, r[0] + 27, by + 16, hover && !open ? 0xFFFFFFFF : 0xFFDCD8CC);
                g.fill(r[0] + 9, by + 4, r[0] + 23, by + 12, 0xFF1A1A1C);
                if (!open) g.fill(r[0] + 15, by + 3, r[0] + 17, by + 13, 0xFFE5E2D8);
            } else {
                // Металлическая турникетная кнопка (Нерехта / ПБФ Хомяк)
                g.fill(r[0] + 5, y + 48, r[0] + 21, open ? (y + 62) : (r[1] + 16), flapCol);
                g.fill(r[0] + 2, r[1] + 2, r[0] + r[2] - 2, r[1] + r[3] - 2, hover && !open ? 0xFFFFFFFF : 0xFFD5D8DC);
                g.fill(r[0] + 6, r[1] + 6, r[0] + r[2] - 6, r[1] + r[3] - 6, 0xFF60656B);
                if (open) {
                    // Повернутый горизонтально штырек (открыто)
                    g.fill(r[0] + 7, r[1] + 11, r[0] + 19, r[1] + 15, 0xFFECEFF2);
                } else {
                    // Вертикальный штырек (закрыто)
                    g.fill(r[0] + 11, r[1] + 7, r[0] + 15, r[1] + 19, 0xFFECEFF2);
                }
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        if (this.menu.isUnlocked()) {
            this.renderTooltip(g, mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
    }
}

