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
    private static final int TOTAL_PAGES = 4;

    public ManualBookScreen(int manualType) {
        super(Component.literal("Формуляр противогаза"));
        this.manualType = manualType;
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
            if (page != TOTAL_PAGES - 1) {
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
            default -> new ItemStack(ModItems.KREMNIY_2BL.get());
        };
    }

    private ItemStack getFilterIcon() {
        return switch (manualType) {
            case 0 -> new ItemStack(ModItems.FILTER_PBF.get());
            case 4 -> new ItemStack(ModItems.FILTER_EO18K.get());
            case 5 -> new ItemStack(ModItems.FILTER_KREMNIY.get());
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
            default -> new ItemStack(ModItems.BAG_KREMNIY.get());
        };
    }

    private void drawWrapped(GuiGraphics g, String text, int x, int y, int width, int color) {
        List<FormattedCharSequence> lines = this.font.split(Component.literal(text), width);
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
            default -> 0xFF22252A;
        };

        g.fill(x, y, x + 248, y + 196, coverCol);
        g.fill(x + 4, y + 4, x + 244, y + 192, 0xFFF2E6C9);
        g.drawCenteredString(this.font, "Стр. " + (page + 1) + " / " + TOTAL_PAGES, x + 124, y + 173, 0xFF4A3B28);

        String header = switch (manualType) {
            case 0 -> "ФОРМУЛЯР: ПБФ «ХОМЯК»";
            case 1 -> "ПАСПОРТ: ПРОТИВОГАЗ ГП-5";
            case 2 -> "НАСТАВЛЕНИЕ: ГП-4У";
            case 3 -> "ИНСТРУКЦИЯ: ШЛЕМ-МАСКА ШМС";
            case 4 -> "ФОРМУЛЯР: ПМГ «НЕРЕХТА»";
            default -> "СЕКРЕТНО: КРЕМНИЙ-2БЛ";
        };
        g.drawCenteredString(this.font, header, x + 124, y + 10, 0xFF2B2216);

        if (page == 0) {
            g.renderItem(getMaskIcon(), x + 14, y + 24);
            String p1 = switch (manualType) {
                case 0 -> "ПБФ «Хомяк» (Пидорский Бездонный Фыфка) — название пришло нашему инженеру Повсек Акию в пьяном бреду после того, как он спутал чекушки и выпил ракетного топлива в 1973 году. Назвали его Хомяком не из-за того, что у него есть щёчки, а из-за того, что в нём сдох наш великий инженер (хомяк). Эх, бедный Хома, охуенным хомяком был!";
                case 1 -> "Противогаз «Гражданская Поебота 5» создан в 1960-х годах с бодуна нашими лучшими инженерами Воздуханской Социалистической Республики (сокращённо ВСР). Состоит из настолько тонкого пластика, что даже детям Африки в голод толще хлеб отрезают. Создан этот алкогольный плод в НИИ «Воздух» из самых обдроченных пластиковых компонентов.";
                case 2 -> "Противогаз ГП-4у (или «Гражданская Поебота 4 Уебанская») создан в 1950-х годах каким-то наркоманом в притоне. Состоит из пластиковых стёкол, сделанных в НИИ «Воздух» из самых поёбаных пластиковых компонентов.";
                case 3 -> "Противогаз ШМС (или же «Шумный Мудень Сука») был придуман в 1960-х годах на нашем великом военном заводе НИИ «Чёрнож-Опик». Инженерам под веществами пришла идея сделать противогаз тру-Адама, чтобы могать врага на фронте Малой Токмачки. Стёкла из разбитых чекушек мутные — дальше носа нихуя не увидишь, а под нос места не выделили, так что отрезай или ебани сковородкой.";
                case 4 -> "ПМГ «Нерехта» (Противогаз Мега Гейский) — эту сигму слово пацана сделали наши самые уёбищные военные инженеры, выпившие 40 литров водки в 1963 году за гаражами нашего великого НИИ «Воздух». Собран из стёртых в хлам машинных покрышек, из-за чего белый. Стёкла собраны из спизженных с завода чекушек.";
                default -> "Противогаз «Кремний-2БЛ» (или же «Кремниевая 2 Блядь») — секретный прототип 1989 года из гаражей нашего нового НИИ «Пидор-Ас». Создавался со слоганом «Нам нужны не просто противогазы, а что-то новое и неповторимое» — вот мы и сделали ГП-7, которому уебали в челюху. Стёкла из спизженного аквариума начальника (рыбок засушили под пивас), а резина из пыли и пердежа охранника Пердослава.";
            };
            drawWrapped(g, p1, x + 14, y + 43, 220, 0xFF2B2216);
        } else if (page == 1) {
            g.renderItem(getFilterIcon(), x + 14, y + 24);
            String p2 = switch (manualType) {
                case 0 -> "Резину нам дали самую качественную (нихуя подобного), но я пишу это не под дулом АКМ за свой кривой базар. Стёкла на этот раз нормальные. Фильтры вложили в щёчки (не думали, что затею одобрят), а заглушки сделали так, чтобы если надел — больше не снял. Сделаны из ссаной тряпки и пластика: хватает на пару секунд, после чего в лицо вылетает асбест.";
                case 1 -> "Фильтр от ГП-5 — ебаная залупа, по краешкам которой нежно водят наши шляповоды. Мы любезно снова спиздили весь бюджет на разработку и сборку, а вместо нормальных компонентов от души ебанули асбеста, чтобы ваши лёгкие сгнили. Но вы не умрёте: асбест старый и потерял свойства, а сам противогаз распадается на атомы на голове.";
                case 2 -> "Фильтр от ГП-4у — ебаная хуета, которая в случае опасности нихуя не спасёт тебя от газов и пыли, так как мы позаботились о своей жирной жопе и любезно спиздили весь бюджет страны, оставив на производство копейки.";
                case 3 -> "Наше чудо за 100 литров водки получило переговорное устройство из сливной системы рукомойника. На мембрану денег не хватило, так что натянули туда гондон — из-за чего противогаз орёт так, что слышно аж в Крыму. Резина экспериментальная: въедается в кожу, становясь с лицом одним целым.";
                case 4 -> "Фильтр создан из дырявого алюминия, и в него заложен пластит — как говорил мудрец, «мочи своих, чтобы чужие боялись». Так как из бюджета ничего не спиздили (крышевали как в последний раз), в каждый фильтр вложили детонатор, который может въебать не хуже, чем в Хиросиме в 1945 году.";
                default -> "Над фильтрами не заморачивались, как и над тем, куда их класть: просто взяли сгнившие фильтры от ПБФ «Хомяк» и закинули под жопу грузчику во время того, как он садился на стул. Количество вложенных фильтров не считали, но на испытаниях до того, как изделие рассыпалось вместе с нашими мечтами, мы смогли насадить 8 фильтров — после чего испытуемый сломал шею от тяжести.";
            };
            drawWrapped(g, p2, x + 14, y + 43, 220, 0xFF2B2216);
        } else if (page == 2) {
            g.renderItem(getBagIcon(), x + 14, y + 24);
            String p3 = switch (manualType) {
                case 0 -> "Создавался для десантников и снайперов: противогаз настолько тяжёлый, что десантники полетят головой вниз, а снайперам крепиться. Создан в квартире сотрудника по рисункам его слабоумного сына. Мне осталось два понедельника — крикни «хуй» и найди мой клад, который я закопал, когда с Повсек Акием мы выпили вместо водки ракетного топлива.";
                case 1 -> "Сумка — наша гордость: мы скинулись всем цехом по 1 шекелю и пришили не 1 пуговицу, как у ГП-4у, а целых 2, ещё и наебенили их в чернилах из-под шариковой ручки! Для удобства добавили шайбу незапотевающей плёнки с мышьяком. Над резиной не парились — взяли гнилые ГП-4у и переделали в ГП-5.";
                case 2 -> "Сумка ГП-4у ничем не лучше: она держится лишь на грязи, которая в ней накопилась. Ткань из которой мы делаем сумки не прошла никаких испытаний и может порваться, даже если в ней ничего не лежит. Резина зелёная из-за того, что мы пиздим краску у соседнего завода по производству курток.";
                case 3 -> "Фильтр залупа полная — бюджета не хватило, просто взяли банку из-под старой консервы и насыпали остатки асбеста. Сумка — прорыв технологий: ткань из секонд-хендов, а ремешки позаимствовали с добровольных сборов граждан (спиздили). В бою с ШМС тебя пошлют нахуй, и пока не перебил своих вслепую — тебя заебашат свои.";
                case 4 -> "Сумка — наша великая гордость, так как на ней железные застёжки, которые нам наконец-то выделили (просили со времён ГП-4у). Внутрь мы нихуя не вложили — в стране тяжёлые времена. Резьба размещена прямо у глаза, закрывая одним фильтром весь обзор к хуям, но зато выглядит как чад: можно могнуть врага, а потом этим же противогазом получить пизды.";
                default -> "На этот раз меня пощадили, но держат под тщательным присмотром: единственное, где не спиздили бюджет — это сумки. Наебашили крутилку и змейку, которая отстёгивает пальцы, а вентиль настолько жёсткий, что не расшатался даже от прямого попадания из РПГ (хотя сумка дырявая). Напоследок приделали трубку питьевой системы без проходов — для диггеров через 40 лет. Надеюсь, эту залупу никто не осмелится надеть!";
            };
            drawWrapped(g, p3, x + 14, y + 43, 220, 0xFF2B2216);
        } else {
            g.renderItem(getMaskIcon(), x + 16, y + 28);
            g.renderItem(getFilterIcon(), x + 38, y + 28);
            g.renderItem(getBagIcon(), x + 60, y + 28);
            g.drawString(this.font, "4. ПАМЯТКА ПО ЭКСПЛУАТАЦИИ:", x + 84, y + 32, 0xFF8B1A1A, false);
            g.drawString(this.font, "• Shift + ПКМ с маской — вкрутить фильтр (Кремний: до 8 шт.).", x + 16, y + 54, 0xFF2B2216, false);
            g.drawString(this.font, "• Удерживайте ПКМ с фильтром — сорвать пломбу.", x + 16, y + 68, 0xFF2B2216, false);
            g.drawString(this.font, "• Shift + ПКМ по фильтру — проверка по запаху.", x + 16, y + 82, 0xFF2B2216, false);
            g.drawString(this.font, "• ПКМ с сумкой — открыть застёжку/молнию, Shift+ПКМ — надеть.", x + 16, y + 96, 0xFF2B2216, false);
            g.drawString(this.font, "• ПКМ с предметом по открытому ящику — положить.", x + 16, y + 110, 0xFF2B2216, false);
            g.drawString(this.font, "• ПКМ карточкой Супер Суса по ящику — улучшить до Кремний-2БЛ.", x + 16, y + 124, 0xFF2B2216, false);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }
}
