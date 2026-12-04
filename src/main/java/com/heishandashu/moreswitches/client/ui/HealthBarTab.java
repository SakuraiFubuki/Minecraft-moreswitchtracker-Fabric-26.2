package com.heishandashu.moreswitches.client.ui;

import com.heishandashu.moreswitches.config.HealthBarCategory;
import com.heishandashu.moreswitches.config.ModSettings;
import com.heishandashu.moreswitches.i18n.ModLang;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

final class HealthBarTab implements SettingsTab {
    private static final int LABEL_X = 26;
    private static final int TOGGLE_WIDTH = 42;
    private static final int TOGGLE_HEIGHT = 18;
    private static final int CYCLE_WIDTH = 116;
    private static final int CYCLE_HEIGHT = 20;
    private static final int ROW_HEIGHT_MAX = 34;
    private static final int ROW_HEIGHT_MIN = 20;
    private static final int LINE_STEP = 10;
    private static final int TEXT_PRIMARY = -1;
    private static final int TEXT_DESCRIPTION = -7697782;
    private static final int TEXT_DIVIDER = 620756991;
    private static final int ROW_DISPLAY = 0;
    private static final int ROW_SIZE = 1;
    private static final int ROW_COUNT = 6;
    private static final HealthBarCategory[] CATEGORIES = new HealthBarCategory[]{
        HealthBarCategory.MONSTER, HealthBarCategory.VILLAGER, HealthBarCategory.GOLEM, HealthBarCategory.ANIMAL
    };
    private SettingsScreen host;
    private Button displayButton;
    private Button sizeButton;
    private final List<ToggleSwitchWidget> categoryToggles = new ArrayList<>();
    private int rowHeight = 34;
    private int rowsTop;
    private int descriptionLines;
    private int scrollOffset;
    private int maxScroll;

    @Override
    public String titleKey() {
        return "moreswitchtracker.tab.health";
    }

    @Override
    public String hintKey() {
        return "moreswitchtracker.hint.health";
    }

    @Override
    public void init(SettingsScreen host) {
        this.host = host;
        int top = host.contentTop();
        int bottom = host.contentBottom();
        int viewHeight = Math.max(1, bottom - top);
        int available = Math.max(120, viewHeight);
        this.rowHeight = clamp(available / 6, 20, 34);
        this.descriptionLines = this.rowHeight >= 32 ? 1 : 0;
        int blockHeight = this.rowHeight * 6;
        this.rowsTop = top + Math.max(0, (viewHeight - blockHeight) / 2);
        this.maxScroll = Math.max(0, blockHeight - Math.max(1, bottom - this.rowsTop));
        this.scrollOffset = clamp(this.scrollOffset, 0, this.maxScroll);
        this.displayButton = Button.builder(Component.literal(displayLabel()), pressed -> this.cycleDisplay()).bounds(0, 0, 116, 20).build();
        host.addTabWidget(this.displayButton);
        this.sizeButton = Button.builder(Component.literal(sizeLabel()), pressed -> this.cycleSize()).bounds(0, 0, 116, 20).build();
        host.addTabWidget(this.sizeButton);
        this.categoryToggles.clear();

        for (HealthBarCategory category : CATEGORIES) {
            ToggleSwitchWidget toggle = new ToggleSwitchWidget(
                0,
                0,
                42,
                18,
                Component.literal(categoryName(category)),
                () -> ModSettings.get().isHealthBarEnabled(category),
                value -> ModSettings.get().setHealthBarEnabled(category, value)
            );
            this.categoryToggles.add(toggle);
            host.addTabWidget(toggle);
        }

        this.layoutControls();
    }

    private void cycleDisplay() {
        ModSettings.get().setHealthBarDisplay(ModSettings.get().healthBarDisplay().next());
        this.displayButton.setMessage(Component.literal(displayLabel()));
    }

    private void cycleSize() {
        ModSettings.get().setHealthBarSize(ModSettings.get().healthBarSize().next());
        this.sizeButton.setMessage(Component.literal(sizeLabel()));
    }

    private static String displayLabel() {
        return ModLang.text("moreswitchtracker.health.display." + ModSettings.get().healthBarDisplay().id());
    }

    private static String sizeLabel() {
        return ModLang.text("moreswitchtracker.health.size." + ModSettings.get().healthBarSize().id());
    }

    private static String categoryName(HealthBarCategory category) {
        return ModLang.text("moreswitchtracker.health." + category.id());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int top = this.host.contentTop();
        int bottom = this.host.contentBottom();
        int listRight = this.host.guiWidth() - 26;
        graphics.enableScissor(20, top, listRight + 6, bottom);

        for (int row = 0; row < 6; row++) {
            int rowY = this.rowsTop + row * this.rowHeight - this.scrollOffset;
            if (rowY + this.rowHeight > top && rowY < bottom) {
                List<HealthBarTab.RowLine> lines = this.rowLines(row);
                int startY = rowY + Math.max(2, (this.rowHeight - lines.size() * 10) / 2);

                for (int line = 0; line < lines.size(); line++) {
                    HealthBarTab.RowLine rowLine = lines.get(line);
                    graphics.text(this.host.guiFont(), rowLine.text(), 26, startY + line * 10, rowLine.color());
                }

                if (row < 5) {
                    int dividerY = rowY + this.rowHeight - 1;
                    graphics.fill(20, dividerY, listRight + 6, dividerY + 1, 620756991);
                }
            }
        }

        graphics.disableScissor();
        this.drawScrollbar(graphics, top, bottom);
    }

    private List<HealthBarTab.RowLine> rowLines(int row) {
        List<HealthBarTab.RowLine> lines = new ArrayList<>();
        if (row == 0) {
            lines.add(new HealthBarTab.RowLine(Component.literal(ModLang.text("moreswitchtracker.health.display.label")), -1));
            this.addDescription(lines, "moreswitchtracker.health.display.desc");
        } else if (row == 1) {
            lines.add(new HealthBarTab.RowLine(Component.literal(ModLang.text("moreswitchtracker.health.size.label")), -1));
            this.addDescription(lines, "moreswitchtracker.health.size.desc");
        } else {
            HealthBarCategory category = CATEGORIES[row - 2];
            lines.add(new HealthBarTab.RowLine(Component.literal(categoryName(category)), -1));
            this.addDescription(lines, "moreswitchtracker.health.category.desc");
        }

        return lines;
    }

    private void addDescription(List<HealthBarTab.RowLine> lines, String key) {
        if (this.descriptionLines > 0) {
            String text = ModLang.text(key);
            if (!text.equals(key) && !text.isBlank()) {
                lines.add(new HealthBarTab.RowLine(Component.literal(text), -7697782));
            }
        }
    }

    private void drawScrollbar(GuiGraphicsExtractor graphics, int viewTop, int viewBottom) {
        if (this.maxScroll > 0) {
            int x = this.host.guiWidth() - 8;
            int trackHeight = Math.max(1, viewBottom - viewTop);
            graphics.fill(x, viewTop, x + 3, viewBottom, 822083583);
            int thumbHeight = Math.max(16, trackHeight * trackHeight / (trackHeight + this.maxScroll));
            int travel = trackHeight - thumbHeight;
            int thumbY = viewTop + travel * this.scrollOffset / this.maxScroll;
            graphics.fill(x, thumbY, x + 3, thumbY + thumbHeight, -1862270977);
        }
    }

    private void layoutControls() {
        int top = this.host.contentTop();
        int bottom = this.host.contentBottom();
        int rightX = this.host.guiWidth() - 26;
        int cycleX = rightX - 116;
        int toggleX = rightX - 42;

        for (int row = 0; row < 6; row++) {
            int rowY = this.rowsTop + row * this.rowHeight - this.scrollOffset;
            boolean visible = rowY + this.rowHeight > top && rowY < bottom;
            if (row == 0) {
                this.place(this.displayButton, cycleX, rowY, 20, visible);
            } else if (row == 1) {
                this.place(this.sizeButton, cycleX, rowY, 20, visible);
            } else {
                ToggleSwitchWidget toggle = this.categoryToggles.get(row - 2);
                this.place(toggle, toggleX, rowY, 18, visible);
            }
        }
    }

    private void place(AbstractWidget widget, int x, int rowY, int height, boolean visible) {
        widget.setX(x);
        widget.setY(visible ? rowY + (this.rowHeight - height) / 2 : -1000);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.maxScroll <= 0) {
            return false;
        } else {
            int next = clamp(this.scrollOffset - (int)Math.round(scrollY * 14.0), 0, this.maxScroll);
            if (next != this.scrollOffset) {
                this.scrollOffset = next;
                this.layoutControls();
            }

            return true;
        }
    }

    private static int clamp(int value, int min, int max) {
        return value < min ? min : Math.min(value, max);
    }

    private record RowLine(Component text, int color) {
    }
}
