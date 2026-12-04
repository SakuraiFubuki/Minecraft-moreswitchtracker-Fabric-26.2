package com.heishandashu.tracker.client.ui;

import com.heishandashu.tracker.client.module.ClientTrackerModules;
import com.heishandashu.tracker.client.module.coords.CoordState;
import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class TrackerSettingsScreen extends Screen {
    private static final int TITLE_HEIGHT = 46;
    private static final int FOOTER_HEIGHT = 44;
    private static final int ROW_HEIGHT_MAX = 42;
    private static final int ROW_HEIGHT_MIN = 24;
    private static final int LABEL_X = 26;
    private static final int TOGGLE_WIDTH = 42;
    private static final int TOGGLE_HEIGHT = 18;
    private static final int LINE_STEP = 10;
    private static final int COORD_FIELD_WIDTH = 150;
    private static final int COORD_FIELD_MIN_WIDTH = 70;
    private CoordinateField coordField;
    private int coordRow = -1;
    private int coordFieldWidth;
    private final Screen parent;
    private final List<String> moduleIds = new ArrayList<>();
    private int rowHeight = 42;
    private int rowsTop = 46;
    private int descriptionLines;
    private int scrollOffset;
    private int maxScroll;
    private final List<ToggleSwitchWidget> toggles = new ArrayList<>();

    public TrackerSettingsScreen(Screen parent) {
        super(Component.translatable("tracker.settings.title"));
        this.parent = parent;
    }

    protected void init() {
        this.moduleIds.clear();
        List<TrackerModule> modules = TrackerModules.all();

        for (TrackerModule module : modules) {
            this.moduleIds.add(module.id());
        }

        int rowCount = Math.max(1, modules.size());
        int available = Math.max(24 * rowCount, this.height - 46 - 44);
        this.rowHeight = clamp(available / rowCount, 24, 42);
        this.descriptionLines = this.rowHeight >= 42 ? 2 : (this.rowHeight >= 32 ? 1 : 0);
        int blockHeight = this.rowHeight * rowCount;
        this.rowsTop = 46 + Math.max(0, (this.height - 46 - 44 - blockHeight) / 2);
        int viewHeight = Math.max(1, this.height - 44 - this.rowsTop);
        this.maxScroll = Math.max(0, blockHeight - viewHeight);
        this.scrollOffset = clamp(this.scrollOffset, 0, this.maxScroll);
        this.toggles.clear();

        for (int i = 0; i < modules.size(); i++) {
            TrackerModule module = modules.get(i);
            ToggleSwitchWidget toggle = new ToggleSwitchWidget(
                0,
                0,
                42,
                18,
                Component.translatable(nameKey(module.id())),
                () -> TrackerModules.isEnabled(module),
                value -> this.setModuleEnabled(module.id(), value)
            );
            this.toggles.add(toggle);
            this.addRenderableWidget(toggle);
        }

        this.coordRow = this.moduleIds.indexOf("custom_coord_tracking");
        this.coordField = null;
        this.coordFieldWidth = 0;
        if (this.coordRow >= 0) {
            int roomForField = this.width - 26 - 42 - 26 - 12;
            int width = Math.min(150, roomForField);
            if (width >= 70) {
                this.coordFieldWidth = width;
                this.coordField = new CoordinateField(this.font, width, this::onCoordinateTyped);
                this.coordField.setTextQuietly(savedCoordinateText());
                this.addRenderableWidget(this.coordField.widget());
            }
        }

        this.layoutToggles();
        int buttonY = this.height - 27;
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(this.width / 2 - 100, buttonY, 200, 20).build());
        int keybindsWidth = Math.min(120, this.width / 2 - 100 - 26 - 8);
        if (keybindsWidth >= 70) {
            Minecraft minecraft = Minecraft.getInstance();
            this.addRenderableWidget(
                Button.builder(
                        Component.translatable("tracker.settings.keybinds"), button -> minecraft.gui.setScreen(new KeyBindsScreen(this, minecraft.options))
                    )
                    .bounds(26, buttonY, keybindsWidth, 20)
                    .build()
            );
        }
    }

    private void setModuleEnabled(String id, boolean enabled) {
        TrackerModules.setEnabled(id, enabled);
        ClientTrackerModules.notifyEnabledChanged(id, enabled);
    }

    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int centre = this.width / 2;
        g.centeredText(this.font, Component.translatable("tracker.settings.title"), centre, 16, -1);
        g.centeredText(this.font, Component.translatable("tracker.settings.title.en"), centre, 28, -5592406);
        g.fill(centre - 140, 38, centre + 140, 39, 1090519039);
        int viewTop = this.rowsTop;
        int viewBottom = this.height - 44;
        int maxRowLines = 2 + this.descriptionLines;

        for (int i = 0; i < this.moduleIds.size(); i++) {
            String id = this.moduleIds.get(i);
            int rowY = this.rowsTop + i * this.rowHeight - this.scrollOffset;
            if (rowY + this.rowHeight > viewTop && rowY < viewBottom) {
                List<TrackerSettingsScreen.RowLine> lines = rowLines(id);
                int drawn = Math.min(lines.size(), maxRowLines);
                int startY = rowY + Math.max(2, (this.rowHeight - drawn * 10) / 2);
                int labelRight = this.rightEdgeOfRow(i) - 6;
                boolean clip = labelRight > 26;
                if (clip) {
                    g.enableScissor(26, Math.max(viewTop, rowY), labelRight, Math.min(viewBottom, rowY + this.rowHeight));
                }

                for (int line = 0; line < drawn; line++) {
                    int lineY = startY + line * 10;
                    if (lineY >= viewTop - 4 && lineY <= viewBottom - 8) {
                        TrackerSettingsScreen.RowLine row = lines.get(line);
                        g.text(this.font, row.text(), 26, lineY, row.color());
                    }
                }

                if (clip) {
                    g.disableScissor();
                }

                if (i < this.moduleIds.size() - 1) {
                    int dividerY = rowY + this.rowHeight - 1;
                    if (dividerY > viewTop && dividerY < viewBottom) {
                        g.fill(20, dividerY, this.width - 26 + 6, dividerY + 1, 620756991);
                    }
                }
            }
        }

        this.drawScrollbar(g, viewTop, viewBottom);
        Component hint = Component.translatable("tracker.settings.hint", new Object[]{Component.keybind("key.tracker.open_settings")});
        g.centeredText(this.font, hint, centre, this.height - 40, -7303024);
        this.showRowTooltip(g, mouseX, mouseY);
    }

    private int rightEdgeOfRow(int row) {
        int toggleX = this.width - 26 - 42;
        return this.coordField != null && row == this.coordRow ? toggleX - 6 - this.coordFieldWidth : toggleX;
    }

    private void drawScrollbar(GuiGraphicsExtractor g, int viewTop, int viewBottom) {
        if (this.maxScroll > 0) {
            int x = this.width - 6;
            int trackHeight = Math.max(1, viewBottom - viewTop);
            g.fill(x, viewTop, x + 3, viewBottom, 822083583);
            int thumbHeight = Math.max(16, trackHeight * trackHeight / (trackHeight + this.maxScroll));
            int travel = trackHeight - thumbHeight;
            int thumbY = viewTop + (this.maxScroll == 0 ? 0 : travel * this.scrollOffset / this.maxScroll);
            g.fill(x, thumbY, x + 3, thumbY + thumbHeight, -1862270977);
        }
    }

    private void layoutToggles() {
        int viewTop = this.rowsTop;
        int viewBottom = this.height - 44;
        int toggleX = this.width - 26 - 42;

        for (int i = 0; i < this.toggles.size(); i++) {
            int rowY = this.rowsTop + i * this.rowHeight - this.scrollOffset;
            boolean visible = rowY + this.rowHeight > viewTop && rowY < viewBottom;
            ToggleSwitchWidget toggle = this.toggles.get(i);
            toggle.setX(toggleX);
            toggle.setY(visible ? rowY + (this.rowHeight - 18) / 2 : -1000);
        }

        if (this.coordField != null) {
            int rowY = this.rowsTop + this.coordRow * this.rowHeight - this.scrollOffset;
            boolean visible = rowY + this.rowHeight > viewTop && rowY < viewBottom;
            EditBox box = this.coordField.widget();
            box.setX(toggleX - 6 - this.coordFieldWidth);
            box.setY(visible ? rowY + (this.rowHeight - 18) / 2 : -1000);
        }
    }

    private void onCoordinateTyped(String text) {
        Minecraft minecraft = Minecraft.getInstance();
        CoordState.Point parsed = CoordState.parseTyped(text, minecraft.level == null ? null : minecraft.level.dimension().identifier().toString());
        if (parsed != null) {
            CoordState.store(parsed.dimension(), parsed.x(), parsed.y(), parsed.z());
            if (!TrackerModules.isEnabled("custom_coord_tracking")) {
                this.setModuleEnabled("custom_coord_tracking", true);
            }
        }
    }

    private static String savedCoordinateText() {
        CoordState.Point point = CoordState.point();
        return point == null ? "" : point.editable();
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.maxScroll <= 0) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        } else {
            int next = clamp(this.scrollOffset - (int)Math.round(scrollY * 14.0), 0, this.maxScroll);
            if (next != this.scrollOffset) {
                this.scrollOffset = next;
                this.layoutToggles();
            }

            return true;
        }
    }

    private void showRowTooltip(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int toggleX = this.width - 26 - 42;

        for (int i = 0; i < this.moduleIds.size(); i++) {
            int rowY = this.rowsTop + i * this.rowHeight - this.scrollOffset;
            if (mouseY >= rowY && mouseY < rowY + this.rowHeight && mouseX >= 20 && mouseX <= toggleX - 6) {
                int toggleY = rowY + (this.rowHeight - 18) / 2;
                boolean overToggle = mouseX >= toggleX - 4 && mouseX <= toggleX + 42 + 4 && mouseY >= toggleY && mouseY <= toggleY + 18;
                if (overToggle) {
                    return;
                }

                if (this.coordField != null && i == this.coordRow) {
                    int fieldX = toggleX - 6 - this.coordFieldWidth;
                    if (mouseX >= fieldX - 4 && mouseX <= fieldX + this.coordFieldWidth + 4 && mouseY >= toggleY && mouseY <= toggleY + 18) {
                        return;
                    }
                }

                String id = this.moduleIds.get(i);
                List<Component> tooltip = new ArrayList<>();

                for (TrackerSettingsScreen.RowLine row : rowLines(id)) {
                    tooltip.add(tooltip.size() == 0 ? row.text().copy() : row.text().copy().withStyle(ChatFormatting.GRAY));
                }

                g.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
                return;
            }
        }
    }

    private static List<TrackerSettingsScreen.RowLine> rowLines(String id) {
        List<TrackerSettingsScreen.RowLine> lines = new ArrayList<>();
        Component name = Component.translatable(nameKey(id));
        Component nameEn = Component.translatable(nameKeyEn(id));
        lines.add(new TrackerSettingsScreen.RowLine(name, -1));
        if (!nameEn.getString().equals(name.getString())) {
            lines.add(new TrackerSettingsScreen.RowLine(nameEn, -5592406));
        }

        Component description = Component.translatable(descKey(id));
        Component descriptionEn = Component.translatable(descKeyEn(id));
        if (!description.getString().isEmpty()) {
            lines.add(new TrackerSettingsScreen.RowLine(description, -7697782));
            if (!descriptionEn.getString().equals(description.getString())) {
                lines.add(new TrackerSettingsScreen.RowLine(descriptionEn, -9539986));
            }
        }

        return lines;
    }

    public void onClose() {
        Minecraft.getInstance().gui.setScreen(this.parent);
    }

    public boolean isPauseScreen() {
        return false;
    }

    private static int clamp(int value, int min, int max) {
        return value < min ? min : Math.min(value, max);
    }

    private static String nameKey(String id) {
        return "tracker.module." + id + ".name";
    }

    private static String nameKeyEn(String id) {
        return "tracker.module." + id + ".name.en";
    }

    private static String descKey(String id) {
        return "tracker.module." + id + ".desc";
    }

    private static String descKeyEn(String id) {
        return "tracker.module." + id + ".desc.en";
    }

    private record RowLine(Component text, int color) {
    }
}
