package com.heishandashu.moreswitches.client.ui;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.config.ModSettings;
import com.heishandashu.moreswitches.i18n.ModLang;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class SettingsScreen extends Screen {
    private static final int PADDING_X = 20;
    private static final int TAB_TOP = 10;
    private static final int TAB_HEIGHT = 22;
    private static final int TAB_GAP = 4;
    private static final int LANGUAGE_GAP = 12;
    private static final int HEADER_BOTTOM = 44;
    private static final int FOOTER_HEIGHT = 44;
    private static final int DONE_WIDTH = 200;
    private static final int DONE_HEIGHT = 20;
    private static final int PREFERRED_TAB_WIDTH = 104;
    private static final int MIN_TAB_WIDTH = 46;
    private static final int PREFERRED_LANGUAGE_WIDTH = 104;
    private static final int MIN_LANGUAGE_WIDTH = 76;
    private static final int TEXT_COLOR_HINT = -7303024;
    private static final int TAB_ACTIVE_COLOR = -1;
    private static final int DIVIDER_COLOR = 822083583;
    private static final String[] DEBUG_TAB_KEYS = new String[]{"switches", "tracker", "display", "health", "customize"};
    private final Screen parent;
    private final SettingsTab[] tabs = new SettingsTab[]{
        new SwitchesSettingsTab(), new TrackerSettingsTab(), new FreeGuiScaleTab(), new HealthBarTab(), new CustomizeTab()
    };
    private int activeIndex = initialTab();
    private int contentTop = 44;
    private int contentBottom;
    private int tabWidth = 104;
    private int languageWidth = 104;

    public SettingsScreen(Screen parent) {
        super(Component.literal(ModLang.text("moreswitchtracker.screen.title")));
        this.parent = parent;
    }

    private static int initialTab() {
        String requested = System.getProperty("moreswitchtracker.debugTab");
        if (requested == null) {
            return 0;
        } else {
            String trimmed = requested.trim();

            for (int index = 0; index < DEBUG_TAB_KEYS.length; index++) {
                if (DEBUG_TAB_KEYS[index].equalsIgnoreCase(trimmed)) {
                    return index;
                }
            }

            return 0;
        }
    }

    protected void init() {
        this.contentTop = 44;
        this.contentBottom = Math.max(this.contentTop + 1, this.height - 44);
        this.languageWidth = Math.max(76, Math.min(104, Math.max(1, this.width / 5)));
        int tabGaps = 4 * (this.tabs.length - 1);
        int available = this.width - 40 - this.languageWidth - 12 - tabGaps;
        this.tabWidth = Math.max(46, Math.min(104, Math.max(1, available / this.tabs.length)));
        int x = 20;

        for (int index = 0; index < this.tabs.length; index++) {
            int target = index;
            String label = this.fit(ModLang.text(this.tabs[index].titleKey()), this.tabWidth - 8);
            Button button = Button.builder(Component.literal(label), pressed -> this.selectTab(target)).bounds(x, 10, this.tabWidth, 22).build();
            this.addRenderableWidget(button);
            x += this.tabWidth + 4;
        }

        this.addLanguageButton();
        int buttonY = this.height - 20 - 8;
        this.addRenderableWidget(
            Button.builder(Component.literal(ModLang.text("moreswitchtracker.screen.done")), buttonx -> this.onClose())
                .bounds(this.width / 2 - 100, buttonY, 200, 20)
                .build()
        );
        this.tabs[this.activeIndex].init(this);
    }

    private void selectTab(int index) {
        if (index != this.activeIndex && index >= 0 && index < this.tabs.length) {
            this.activeIndex = index;
            MoreSwitchesMod.LOGGER.info("[{}] tab selected: {}", "moreswitchtracker", this.tabs[index].titleKey());
            this.rebuildWidgets();
        }
    }

    private void addLanguageButton() {
        String full = ModLang.text("moreswitchtracker.screen.language").replace("%s", languageLabel(ModSettings.get().language()));
        Button button = Button.builder(Component.literal(this.fit(full, this.languageWidth - 8)), pressed -> this.cycleLanguage())
            .bounds(this.width - 20 - this.languageWidth, 10, this.languageWidth, 22)
            .tooltip(Tooltip.create(Component.literal(ModLang.text("moreswitchtracker.screen.language.tooltip"))))
            .build();
        this.addRenderableWidget(button);
    }

    private static String languageLabel(String choice) {
        return switch (choice) {
            case "zh_cn" -> ModLang.text("moreswitchtracker.screen.language.zh_cn");
            case "en_us" -> ModLang.text("moreswitchtracker.screen.language.en_us");
            default -> ModLang.text("moreswitchtracker.screen.language.auto");
        };
    }

    private void cycleLanguage() {
        String var2 = ModSettings.get().language();

        String next = switch (var2) {
            case "zh_cn" -> "en_us";
            case "en_us" -> "auto";
            default -> "zh_cn";
        };
        ModSettings.get().setLanguage(next);
        MoreSwitchesMod.LOGGER.info("[{}] language set to {}", "moreswitchtracker", next);
        this.rebuildWidgets();
    }

    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int activeX = 20 + this.activeIndex * (this.tabWidth + 4);
        graphics.fill(activeX, 30, activeX + this.tabWidth, 32, -1);
        graphics.fill(20, 40, this.width - 20, 41, 822083583);
        this.tabs[this.activeIndex].extractRenderState(graphics, mouseX, mouseY, partialTick);
        String hint = ModLang.text(this.tabs[this.activeIndex].hintKey()).replace("%s", SettingsHint.keyLabel());
        graphics.centeredText(this.font, hint, this.width / 2, this.height - 40, -7303024);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return mouseY >= this.contentTop && mouseY < this.contentBottom && this.tabs[this.activeIndex].mouseScrolled(mouseX, mouseY, scrollX, scrollY)
            ? true
            : super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return this.tabs[this.activeIndex].mouseClicked(event, doubleClick) ? true : super.mouseClicked(event, doubleClick);
    }

    public boolean mouseReleased(MouseButtonEvent event) {
        boolean handled = super.mouseReleased(event);
        this.tabs[this.activeIndex].mouseReleased();
        return handled;
    }

    public boolean keyPressed(KeyEvent event) {
        return this.tabs[this.activeIndex].keyPressed(event) ? true : super.keyPressed(event);
    }

    public void onClose() {
        Minecraft.getInstance().gui.setScreen(this.parent);
    }

    public boolean isPauseScreen() {
        return false;
    }

    public <T extends AbstractWidget> T addTabWidget(T widget) {
        return (T)this.addRenderableWidget(widget);
    }

    public int contentTop() {
        return this.contentTop;
    }

    public int contentBottom() {
        return this.contentBottom;
    }

    public int guiWidth() {
        return this.width;
    }

    public int guiHeight() {
        return this.height;
    }

    public Font guiFont() {
        return this.font;
    }

    private String fit(String text, int maxWidth) {
        if (this.font.width(text) <= maxWidth) {
            return text;
        } else {
            String ellipsis = "…";
            int budget = maxWidth - this.font.width(ellipsis);
            return budget <= 0 ? "" : this.font.plainSubstrByWidth(text, budget) + ellipsis;
        }
    }
}
