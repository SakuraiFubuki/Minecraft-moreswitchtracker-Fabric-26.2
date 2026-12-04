package com.heishandashu.moreswitches.client.ui;

import com.heishandashu.moreswitches.client.feature.ClientFeatures;
import com.heishandashu.moreswitches.client.feature.FireworkCooldownModule;
import com.heishandashu.moreswitches.config.SwitchDefinition;
import com.heishandashu.moreswitches.config.SwitchIds;
import com.heishandashu.moreswitches.i18n.ModLang;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

final class SwitchesSettingsTab implements SettingsTab {
    private static final int PADDING_X = 24;
    private static final int LABEL_GAP = 8;
    private static final int LINE_STEP = 11;
    private static final int PREFERRED_ROW_HEIGHT = 37;
    private static final int MIN_ROW_HEIGHT = 26;
    private static final int SCROLLBAR_WIDTH = 4;
    private static final int SCROLLBAR_GAP = 4;
    private static final int SCROLL_ARROW_HEIGHT = 9;
    private static final int TEXT_COLOR_PRIMARY = -1;
    private static final int TEXT_COLOR_HINT = -7303024;
    private static final int DIVIDER_COLOR = 620756991;
    private static final int SCROLLBAR_TRACK = 822083583;
    private static final int SCROLLBAR_THUMB = -3750202;
    private static final int SCROLLBAR_ARROW = -6250336;
    private SettingsScreen host;
    private final List<String> switchIds = new ArrayList<>();
    private final List<ToggleSwitchWidget> toggles = new ArrayList<>();
    private int rowHeight = 37;
    private int viewportTop;
    private int viewportHeight;
    private int contentHeight;
    private int scrollOffset;

    @Override
    public String titleKey() {
        return "moreswitchtracker.tab.switches";
    }

    @Override
    public String hintKey() {
        return "moreswitchtracker.hint.switches";
    }

    @Override
    public void init(SettingsScreen host) {
        this.host = host;
        this.switchIds.clear();

        for (SwitchDefinition definition : SwitchIds.all()) {
            this.switchIds.add(definition.id());
        }

        this.viewportTop = host.contentTop();
        this.viewportHeight = Math.max(0, host.contentBottom() - this.viewportTop);
        this.layoutRows();
        this.clampScroll();
        this.toggles.clear();
        int toggleX = host.guiWidth() - 24 - 44;
        int toggleHeight = Math.max(10, Math.min(18, this.rowHeight - 4));

        for (String switchId : this.switchIds) {
            ToggleSwitchWidget toggle = new ToggleSwitchWidget(
                toggleX,
                this.rowScreenY(this.toggles.size()) + (this.rowHeight - toggleHeight) / 2,
                44,
                toggleHeight,
                Component.literal(ModLang.switchName(switchId, false)),
                () -> ClientFeatures.isEnabled(switchId),
                value -> ClientFeatures.setEnabled(switchId, value)
            );
            this.toggles.add(toggle);
            host.addTabWidget(toggle);
        }

        this.positionToggles();
    }

    private void layoutRows() {
        int rowCount = Math.max(1, this.switchIds.size());
        this.rowHeight = 37;
        if (this.rowHeight * rowCount > this.viewportHeight && this.viewportHeight > 0) {
            int shared = Math.max(26, this.viewportHeight / rowCount);
            this.rowHeight = shared * rowCount <= this.viewportHeight ? shared : 26;
        }

        this.contentHeight = this.rowHeight * rowCount;
    }

    private boolean canScroll() {
        return this.contentHeight > this.viewportHeight;
    }

    private int maxScroll() {
        return Math.max(0, this.contentHeight - this.viewportHeight);
    }

    private void clampScroll() {
        this.scrollOffset = Math.max(0, Math.min(this.scrollOffset, this.maxScroll()));
    }

    private int rowScreenY(int index) {
        return this.viewportTop + index * this.rowHeight - this.scrollOffset;
    }

    private void positionToggles() {
        int viewportBottom = this.viewportTop + this.viewportHeight;

        for (int index = 0; index < this.toggles.size(); index++) {
            ToggleSwitchWidget toggle = this.toggles.get(index);
            int rowY = this.rowScreenY(index);
            int toggleY = rowY + (this.rowHeight - toggle.getHeight()) / 2;
            toggle.setY(toggleY);
            boolean fullyInside = rowY >= this.viewportTop && rowY + this.rowHeight <= viewportBottom;
            toggle.visible = fullyInside;
            toggle.active = fullyInside;
        }
    }

    private void scrollBy(int pixels) {
        if (this.canScroll()) {
            int before = this.scrollOffset;
            this.scrollOffset += pixels;
            this.clampScroll();
            if (before != this.scrollOffset) {
                this.positionToggles();
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.canScroll() && !(mouseY < this.viewportTop) && !(mouseY >= this.viewportTop + this.viewportHeight)) {
            this.scrollBy((int)(-scrollY * 11.0));
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int barX = this.scrollbarX();
        int top = this.viewportTop + 9;
        int bottom = this.viewportTop + this.viewportHeight - 9;
        if (!this.canScroll() || mouseX < barX - 4 || mouseX > barX + 4 + 4) {
            return false;
        } else if (mouseY >= this.viewportTop && mouseY < this.viewportTop + 9) {
            this.scrollBy(-11);
            return true;
        } else if (mouseY >= this.viewportTop + this.viewportHeight - 9 && mouseY < this.viewportTop + this.viewportHeight) {
            this.scrollBy(11);
            return true;
        } else if (mouseY >= top && mouseY < bottom) {
            int span = Math.max(1, bottom - top);
            this.scrollOffset = (int)((mouseY - top) * this.maxScroll() / span);
            this.clampScroll();
            this.positionToggles();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.drawRows(graphics);
        if (this.canScroll()) {
            this.drawScrollbar(graphics);
        }
    }

    private int scrollbarX() {
        return this.host.guiWidth() - 24 + 4;
    }

    private void drawRows(GuiGraphicsExtractor graphics) {
        if (this.viewportHeight > 0) {
            int labelX = 24;
            int labelRight = this.host.guiWidth() - 24 - 44 - 8;
            if (labelRight > labelX) {
                graphics.enableScissor(labelX, this.viewportTop, labelRight, this.viewportTop + this.viewportHeight);

                try {
                    int viewportBottom = this.viewportTop + this.viewportHeight;

                    for (int index = 0; index < this.switchIds.size(); index++) {
                        int rowY = this.rowScreenY(index);
                        int visible = Math.min(rowY + this.rowHeight, viewportBottom) - Math.max(rowY, this.viewportTop);
                        if (visible >= this.rowHeight / 2) {
                            this.drawRowText(graphics, this.switchIds.get(index), labelX, rowY + this.rowContentOffsetY());
                            if (index < this.switchIds.size() - 1) {
                                int rowDividerY = rowY + this.rowHeight - 1;
                                graphics.fill(24, rowDividerY, this.host.guiWidth() - 24, rowDividerY + 1, 620756991);
                            }
                        }
                    }
                } finally {
                    graphics.disableScissor();
                }
            }
        }
    }

    private void drawScrollbar(GuiGraphicsExtractor graphics) {
        int x = this.scrollbarX();
        int top = this.viewportTop + 9;
        int bottom = this.viewportTop + this.viewportHeight - 9;
        int trackHeight = Math.max(1, bottom - top);
        graphics.fill(x, top, x + 4, bottom, 822083583);
        int thumbHeight = Math.max(8, trackHeight * this.viewportHeight / Math.max(1, this.contentHeight));
        int travel = Math.max(0, trackHeight - thumbHeight);
        int maximum = this.maxScroll();
        int thumbY = top + (maximum == 0 ? 0 : travel * this.scrollOffset / maximum);
        graphics.fill(x, thumbY, x + 4, thumbY + thumbHeight, -3750202);
        this.drawArrow(graphics, x, this.viewportTop, true);
        this.drawArrow(graphics, x, this.viewportTop + this.viewportHeight - 9, false);
    }

    private void drawArrow(GuiGraphicsExtractor graphics, int x, int y, boolean up) {
        int centre = x + 2;
        int rows = 5;

        for (int row = 0; row < rows; row++) {
            int halfWidth = Math.min(row, 2);
            int rowY = up ? y + 4 - row : y + 4 + row;
            graphics.fill(centre - halfWidth, rowY, centre + halfWidth + 1, rowY + 1, -6250336);
        }
    }

    private int lineBudget() {
        return Math.max(1, this.rowHeight / 11);
    }

    private int rowContentOffsetY() {
        int block = Math.min(this.lineBudget(), 3) * 11;
        return Math.max(1, (this.rowHeight - block) / 2);
    }

    private void drawRowText(GuiGraphicsExtractor graphics, String switchId, int x, int y) {
        int budget = this.lineBudget();
        int maxWidth = this.host.guiWidth() - 24 - 44 - 8 - x;
        if (maxWidth > 0) {
            String name = ModLang.switchName(switchId, false);
            String description = ModLang.switchDescription(switchId, false);
            if ("firework_cooldown".equals(switchId)) {
                description = description + this.statusSuffix();
            }

            if (budget < 3) {
                if (budget == 2) {
                    graphics.text(this.host.guiFont(), this.fit(name, maxWidth), x, y, -1);
                    graphics.text(this.host.guiFont(), this.fit(description, maxWidth), x, y + 11, -7303024);
                } else {
                    graphics.text(this.host.guiFont(), this.fit(name, maxWidth), x, y, -1);
                }
            } else {
                graphics.text(this.host.guiFont(), this.fit(name, maxWidth), x, y, -1);
                List<FormattedCharSequence> lines = this.host.guiFont().split(Component.literal(description), maxWidth);
                int room = Math.min(budget - 1, 2);

                for (int line = 0; line < Math.min(room, lines.size()); line++) {
                    graphics.text(this.host.guiFont(), lines.get(line), x, y + 11 * (1 + line), -7303024);
                }
            }
        }
    }

    private String statusSuffix() {
        int seconds = FireworkCooldownModule.remainingSeconds();
        return seconds <= 0 ? "" : " " + ModLang.text("moreswitchtracker.toast.firework_cooldown").replace("%s", Integer.toString(seconds));
    }

    private String fit(String text, int maxWidth) {
        if (this.host.guiFont().width(text) <= maxWidth) {
            return text;
        } else {
            String ellipsis = "…";
            int budget = maxWidth - this.host.guiFont().width(ellipsis);
            return budget <= 0 ? "" : this.host.guiFont().plainSubstrByWidth(text, budget) + ellipsis;
        }
    }
}
