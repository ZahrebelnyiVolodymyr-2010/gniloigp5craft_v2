package com.gniloygp5ckraft.client;

import com.gniloygp5ckraft.menu.GasMaskBagMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

public class GasMaskBagScreen extends AbstractContainerScreen<GasMaskBagMenu> {
    private int unfastenedMask = 0;

    public GasMaskBagScreen(GasMaskBagMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    private boolean isOpen() {
        return unfastenedMask == 3;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        int type = this.menu.getBagType();

        g.fill(x, y, x + 176, y + 166, 0xFF2B2B2E);
        g.fill(x + 2, y + 2, x + 174, y + 164, 0xFFC6C6C6);

        int bagCol = switch (type) {
            case 0 -> 0xFFA29782;
            case 1 -> 0xFF7B6B38;
            case 2 -> 0xFF4E6340;
            case 3 -> 0xFF968754;
            case 4 -> 0xFF6B7752;
            case 7 -> 0xFF4C6038;
            default -> 0xFF282B30;
        };
        int flapCol = switch (type) {
            case 0 -> 0xFFB5AA94;
            case 1 -> 0xFF8C7B44;
            case 2 -> 0xFF5D754D;
            case 3 -> 0xFFA89862;
            case 4 -> 0xFF7B8860;
            case 7 -> 0xFF5C7245;
            default -> 0xFF363A42;
        };

        g.fill(x + 20, y + 16, x + 156, y + 76, bagCol);
        if (type == 7) {
            int[] camoCols = {0xFF364628, 0xFF6C764A, 0xFF2A2E26, 0xFF4C6038};
            for (int cy = 18; cy < 74; cy += 4) {
                for (int cx = 22; cx < 154; cx += 6) {
                    g.fill(x + cx, y + cy, x + cx + 6, y + cy + 4, camoCols[((cx / 6) * 3 + (cy / 4) * 5) & 3]);
                }
            }
        }
        g.fill(x + 20, y + 16, x + 156, y + 18, 0xFF1E1E20);
        g.fill(x + 20, y + 74, x + 156, y + 76, 0xFF1E1E20);
        g.fill(x + 20, y + 16, x + 22, y + 76, 0xFF1E1E20);
        g.fill(x + 154, y + 16, x + 156, y + 76, 0xFF1E1E20);

        for (int i = 0; i < 4; i++) {
            int sx = x + 52 + i * 18;
            int sy = y + 36;
            g.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
            g.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
        }

        if (!isOpen()) {
            g.fill(x + 22, y + 18, x + 154, y + 66, flapCol);
            if (type == 7) {
                int[] camoCols = {0xFF364628, 0xFF6C764A, 0xFF2A2E26, 0xFF5C7245};
                for (int cy = 18; cy < 65; cy += 4) {
                    for (int cx = 22; cx < 154; cx += 6) {
                        g.fill(x + cx, y + cy, x + cx + 6, y + cy + 4, camoCols[((cx / 6) * 5 + (cy / 4) * 3) & 3]);
                    }
                }
            }
            g.fill(x + 22, y + 65, x + 154, y + 67, 0xFF222222);

            if (type == 7) {
                g.fill(x + 83, y + 18, x + 93, y + 74, 0xFF2B3226);
                g.fill(x + 78, y + 48, x + 98, y + 64, 0xFF16181B);
                g.fill(x + 75, y + 52, x + 78, y + 60, 0xFF2A2D32);
                g.fill(x + 98, y + 52, x + 101, y + 60, 0xFF2A2D32);
                g.fill(x + 81, y + 51, x + 95, y + 61, 0xFF24272C);
            } else if (type == 6) {
                int cx = x + 88;
                int cy = y + 46;

                for (int step = 0; step < 3; step++) {
                    int lx = cx - 18 + step * 14;
                    int ly = y + 29;
                    g.fill(lx - 1, ly - 1, lx + 9, ly + 4, 0xFF141517);
                    g.fill(lx, ly, lx + 8, ly + 3, step < unfastenedMask ? 0xFF42D65C : 0xFF6B2222);
                }

                g.fill(cx - 15, cy - 15, cx + 15, cy + 15, 0xFF141517);
                g.fill(cx - 13, cy - 13, cx + 13, cy + 13, 0xFFD92B2B);
                g.fill(cx - 9, cy - 9, cx + 9, cy + 9, flapCol);

                if (unfastenedMask % 2 == 0) {
                    g.fill(cx - 12, cy - 2, cx + 12, cy + 2, 0xFFD92B2B);
                    g.fill(cx - 2, cy - 12, cx + 2, cy + 12, 0xFFD92B2B);
                } else {
                    for (int d = -9; d <= 9; d++) {
                        g.fill(cx + d - 2, cy + d - 2, cx + d + 2, cy + d + 2, 0xFFD92B2B);
                        g.fill(cx + d - 2, cy - d - 2, cx + d + 2, cy - d + 2, 0xFFD92B2B);
                    }
                }

                g.fill(cx - 4, cy - 4, cx + 4, cy + 4, 0xFF141517);
                g.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFFB5BDC4);
            } else if (type == 5) {
                boolean dialTurned = (unfastenedMask & 1) != 0;
                boolean zipOpened = (unfastenedMask & 2) != 0;

                g.fill(x + 42, y + 32, x + 64, y + 54, 0xFF151618);
                g.fill(x + 44, y + 34, x + 62, y + 52, dialTurned ? 0xFF3FA65B : 0xFFC8A032);
                if (!dialTurned) {
                    g.fill(x + 51, y + 35, x + 55, y + 51, 0xFF1A1A1A);
                } else {
                    g.fill(x + 45, y + 41, x + 61, y + 45, 0xFF1A1A1A);
                }

                for (int zy = 24; zy <= 58; zy += 4) {
                    g.fill(x + 114, y + zy, x + 124, y + zy + 2, 0xFFB5BDC4);
                }
                int sliderY = zipOpened ? 54 : 24;
                g.fill(x + 111, y + sliderY, x + 127, y + sliderY + 8, zipOpened ? 0xFF3FA65B : 0xFFD43B3B);
            } else if (type == 0) {
                if (unfastenedMask == 0) g.fill(x + 83, y + 58, x + 93, y + 68, 0xFFF2F0EB);
            } else if (type == 1) {
                if ((unfastenedMask & 1) == 0) g.fill(x + 48, y + 58, x + 58, y + 68, 0xFF1A1A1C);
                if ((unfastenedMask & 2) == 0) g.fill(x + 118, y + 58, x + 128, y + 68, 0xFF1A1A1C);
            } else if (type == 2 || type == 4) {
                g.fill(x + 48, y + 58, x + 58, y + 68, (unfastenedMask & 1) == 0 ? 0xFFD8DCE0 : 0xFF55AA55);
                g.fill(x + 118, y + 58, x + 128, y + 68, (unfastenedMask & 2) == 0 ? 0xFFD8DCE0 : 0xFF55AA55);
            } else {
                g.fill(x + 81, y + 20, x + 95, y + 72, 0xFF18181A);
                if (unfastenedMask == 0) g.fill(x + 79, y + 54, x + 97, y + 64, 0xFFB89638);
            }
        } else {
            g.fill(x + 22, y + 18, x + 154, y + 26, flapCol);
        }

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                int sx = x + 8 + c * 18;
                int sy = y + 84 + r * 18;
                g.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
                g.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
            }
        }
        for (int c = 0; c < 9; c++) {
            int sx = x + 8 + c * 18;
            int sy = y + 142;
            g.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
            g.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isOpen()) {
            int rx = (int) mouseX - this.leftPos;
            int ry = (int) mouseY - this.topPos;
            int type = this.menu.getBagType();

            if (type == 7) {
                if (rx >= 72 && rx <= 104 && ry >= 45 && ry <= 67) {
                    unfastenedMask = 3;
                    playClick(1.6F);
                    return true;
                }
            } else if (type == 6) {
                if (rx >= 70 && rx <= 106 && ry >= 28 && ry <= 64) {
                    unfastenedMask++;
                    if (unfastenedMask < 3) {
                        playClick(0.65F + unfastenedMask * 0.2F);
                    } else if (this.minecraft != null && this.minecraft.player != null) {
                        this.minecraft.player.playSound(SoundEvents.PISTON_EXTEND, 0.9F, 1.2F);
                    }
                    return true;
                }
            } else if (type == 5) {
                if (rx >= 40 && rx <= 66 && ry >= 30 && ry <= 56 && (unfastenedMask & 1) == 0) {
                    unfastenedMask |= 1;
                    playClick(1.25F);
                    return true;
                }
                if (rx >= 108 && rx <= 130 && ry >= 22 && ry <= 64 && (unfastenedMask & 2) == 0) {
                    if ((unfastenedMask & 1) == 0) {
                        if (this.minecraft != null && this.minecraft.player != null) {
                            this.minecraft.player.displayClientMessage(Component.literal("Сначала поверните фиксатор-крутилку слева!"), true);
                        }
                        playClick(0.5F);
                        return true;
                    }
                    unfastenedMask |= 2;
                    playClick(1.45F);
                    return true;
                }
            } else if (type == 0 || type == 3) {
                if (rx >= 74 && rx <= 102 && ry >= 48 && ry <= 72) {
                    unfastenedMask = 3;
                    playClick(1.1F);
                    return true;
                }
            } else {
                if (rx >= 42 && rx <= 64 && ry >= 52 && ry <= 72 && (unfastenedMask & 1) == 0) {
                    unfastenedMask |= 1;
                    playClick(1.15F);
                    return true;
                }
                if (rx >= 112 && rx <= 134 && ry >= 52 && ry <= 72 && (unfastenedMask & 2) == 0) {
                    unfastenedMask |= 2;
                    playClick(1.25F);
                    return true;
                }
            }
            if (ry >= 16 && ry <= 76) return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void playClick(float pitch) {
if (this.minecraft != null && this.minecraft.player != null) {
this.minecraft.player.playSound(SoundEvents.LEVER_CLICK, 0.85F, pitch);
}
}
@Override
protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
g.drawString(this.font, this.title, 8, 6, 0x404040, false);
if (!isOpen()) {
String hint = switch (this.menu.getBagType()) {
case 5 -> "Поверните крутилку и расстегните молнию!";
case 6 -> "Прокрутите вентиль гермодвери (" + unfastenedMask + "/3)!";
case 7 -> "Щёлкните по защёлке-фастексу!";
default -> "Расстегните застёжки на сумке!";
};
g.drawCenteredString(this.font, hint, 88, 20, 0xFFE855);
}
}
@Override
public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
this.renderBackground(g);
super.render(g, mouseX, mouseY, partialTick);
if (isOpen()) {
this.renderTooltip(g, mouseX, mouseY);
}
}
}
