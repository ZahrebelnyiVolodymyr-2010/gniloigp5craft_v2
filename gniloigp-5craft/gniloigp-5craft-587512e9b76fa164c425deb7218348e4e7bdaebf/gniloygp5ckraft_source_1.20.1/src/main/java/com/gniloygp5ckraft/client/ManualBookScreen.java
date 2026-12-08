package com.gniloygp5ckraft.client;
import com.gniloygp5ckraft.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import java.util.List;
public class ManualBookScreen extends Screen {
private final int manualType;
private int page = 0;
public ManualBookScreen(int manualType) {
super(Component.literal("Формуляр противогаза"));
this.manualType = manualType;
}
private int getTotalPages() {
return (manualType == 6) ? 6 : 4;
}
@Override
protected void init() {
int x = (this.width - 248) / 2;
int y = (this.height - 196) / 2;
this.addRenderableWidget(Button.builder(Component.literal("Назад"), b -> {
if (page != 0) {
page--;
playTurn();
}
}).bounds(x + 14, y + 168, 62, 18).build());
this.addRenderableWidget(Button.builder(Component.literal("Вперёд"), b -> {
if (page != getTotalPages() - 1) {
page++;
playTurn();
}
}).bounds(x + 172, y + 168, 62, 18).build());
}
private void playTurn() {
if (this.minecraft != null && this.minecraft.player != null) {
this.minecraft.player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F);
}
}
private ItemStack getMaskIcon() {
return switch (manualType) {
case 0 -> new ItemStack(ModItems.PBF_HAMSTER.get());
case 1 -> new ItemStack(ModItems.GP5.get());
case 2 -> new ItemStack(ModItems.GP4U.get());
case 3 -> new ItemStack(ModItems.SHMS_WHITE.get());
case 4 -> new ItemStack(ModItems.PMG_NEREKHTA.get());
case 5 -> new ItemStack(ModItems.KREMNIY_2BL.get());
case 7 -> new ItemStack(ModItems.SANGUR_E2V.get());
default -> new ItemStack(ModItems.GP4U.get());
};
}
private ItemStack getFilterIcon() {
return switch (manualType) {
case 0 -> new ItemStack(ModItems.FILTER_PBF.get());
case 4 -> new ItemStack(ModItems.FILTER_EO18K.get());
case 5 -> new ItemStack(ModItems.FILTER_KREMNIY.get());
case 6 -> new ItemStack(ModItems.RP6_CARTRIDGE.get());
case 7 -> new ItemStack(ModItems.FILTER_SANGUR.get());
default -> new ItemStack(ModItems.FILTER_FPK.get());
};
}
private ItemStack getBagIcon() {
return switch (manualType) {
case 0 -> new ItemStack(ModItems.BAG_PBF.get());
case 1 -> new ItemStack(ModItems.BAG_GP5.get());
case 2 -> new ItemStack(ModItems.BAG_GP4U.get());
case 3 -> new ItemStack(ModItems.BAG_SHMS.get());
case 4 -> new ItemStack(ModItems.BAG_NEREKHTA.get());
case 5 -> new ItemStack(ModItems.BAG_KREMNIY.get());
case 7 -> new ItemStack(ModItems.BAG_SANGUR.get());
default -> new ItemStack(ModItems.RP6_CARTRIDGE.get());
};
}
private void drawWrapped(GuiGraphics g, String text, int x, int y, int width, int color) {
List lines = this.font.split(Component.literal(text), width);
for (int i = 0; i < lines.size(); i++) {
g.drawString(this.font, lines.get(i), x, y + i * 10, color, false);
}
}
@Override
public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
this.renderBackground(g);
int x = (this.width - 248) / 2;
int y = (this.height - 196) / 2;
int coverCol = switch (manualType) {
case 0 -> 0xFF3E4E32;
case 1 -> 0xFF5A482B;
case 2 -> 0xFF545248;
case 3 -> 0xFF6B6244;
case 4 -> 0xFF2B4A48;
case 5 -> 0xFF22252A;
case 6 -> 0xFF8C7324;
default -> 0xFF7A1C1C;
};
g.fill(x, y, x + 248, y + 196, coverCol);
g.fill(x + 4, y + 4, x + 244, y + 192, 0xFFF2E6C9);
g.drawCenteredString(this.font, "Стр. " + (page + 1) + " / " + getTotalPages(), x + 124, y + 173, 0xFF4A3B28);
String header = switch (manualType) {
case 0 -> "ФОРМУЛЯР: ПБФ «ХОМЯК»";
case 1 -> "ПАСПОРТ: ПРОТИВОГАЗ ГП-5";
case 2 -> "НАСТАВЛЕНИЕ: ГП-4У";
case 3 -> "ИНСТРУКЦИЯ: ШЛЕМ-МАСКА ШМС";
case 4 -> "ФОРМУЛЯР: ПМГ «НЕРЕХТА»";
case 5 -> "СЕКРЕТНО: КРЕМНИЙ-2БЛ";
case 6 -> "ПАСПОРТ: ПАТРОН РП-6";
default -> "СЕКРЕТНО: МБ-Т «САНГУР-Е-2В»";
};
g.drawCenteredString(this.font, header, x + 124, y + 10, 0xFF2B2216);
if (manualType == 6) {
g.renderItem(getFilterIcon(), x + 14, y + 24);
if (page == 0) {
drawWrapped(g, "Патрон РП-6, или же «Разрыватель Пуканов 6», разработан в 1998 году в секретном зашифрованном бункере (старом обоссанном бомжами подвале) нашего сверхсекретного НИИ «Взрывной Пердак 2» («Взрывной Пердак 1» ебнул вместе с первыми набросками РП-6). Создавалась эта шутка Аллаха с бодуна, когда полцеха словило белку от палёной водки, которую спиздили на чекушно-водочном заводе неподалёку, из-за чего РП-6 может ебануть, даже если на него косо посмотреть (нехуй даже с ним рядом существовать).", x + 14, y + 43, 220, 0xFF2B2216);
} else if (page == 1) {
drawWrapped(g, "Компоненты строго засекречены: С4, пара снарядов РПГ, обогащённый уран, нейтронный инициатор «Ёжик» (та самая круглая залупа, которую ставят в ядерку, чтобы она ебашила как в последний раз) и пара сгоревших пуканов 13-летних дотеров. Противогаз, для которого эта херабора предназначалась, ебанул вместе с первым заводом, так что цепляйте его куда хотите — хоть на жопу, если у вас нету нужного для него противогаза.", x + 14, y + 43, 220, 0xFF2B2216);
} else if (page == 2) {
drawWrapped(g, "При тестах мы забыли сказать, что его категорически нельзя мочить (можно), из-за чего, как только туда попала наномолекула пота нашего испытуемого, он вместе с остальными испытуемыми ебанул так, что видно было аж в Харькове (испытания проводились в Малых Геевцах), после чего там вместо поля осталось самое глубокое озеро Украины.", x + 14, y + 43, 220, 0xFF2B2216);
} else if (page == 3) {
drawWrapped(g, "На вторых испытаниях дела уже были более удачные: вода сразу не попала, но кто же знал, что именно тогда пойдёт дождь, а испытуемые стояли рядом со складом РП-6 (ебануло так, что по всему миру было слышно, а в Харькове у людей снесло стёкла нахуй). На третьих испытаниях наши испытуемые наконец-то успели надеть эти злоебучие РП-6 и смогли пробегать в них ровно 8 минут, после чего взорвались нахуй (ну а хули нет) — ну хоть на этот раз не было слышно в Харькове.", x + 14, y + 43, 220, 0xFF2B2216);
} else if (page == 4) {
drawWrapped(g, "На четвёртый раз испытуемые не захотели рисковать своим здоровьем, собрались и закидали РП-6 наш НИИ «Взрывной Пердак 2» (они все взорвались вместе с заводом). Взрыв был такой, что аж у Трампа его накладная причёска отлетела нахуй!", x + 14, y + 43, 220, 0xFF2B2216);
} else {
g.renderItem(getMaskIcon(), x + 38, y + 24);
g.drawString(this.font, "ПАМЯТКА ПО ЭКСПЛУАТАЦИИ РП-6:", x + 62, y + 30, 0xFF8B1A1A, false);
g.drawString(this.font, "• 1-е удержание ПКМ — сорвать пломбу.", x + 16, y + 50, 0xFF2B2216, false);
g.drawString(this.font, "• 2-е удержание ПКМ — пуск брикета (шипение, 8 мин).", x + 16, y + 64, 0xFF2B2216, false);
g.drawString(this.font, "• Shift + ПКМ с ГП-4у — акваланг 8 мин, затем удушье!", x + 16, y + 78, 0xFF2B2216, false);
g.drawString(this.font, "• ПКМ по воде (вскрытым) — бомба (1.5–3 мин).", x + 16, y + 92, 0xFF2B2216, false);
g.drawString(this.font, "• Удержание ПКМ с водой — встряхнуть (-10 сек).", x + 16, y + 106, 0xFF2B2216, false);
g.drawString(this.font, "• ЛКМ — швырнуть патрон (взрыв 1 блок).", x + 16, y + 120, 0xFF2B2216, false);
}
super.render(g, mouseX, mouseY, partialTick);
return;
}
