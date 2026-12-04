package com.heishandashu.tracker.client.ui;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ToggleSwitchWidget extends AbstractWidget {
    private static final int TRACK_ON = -12810969;
    private static final int TRACK_ON_LIGHT = -9451174;
    private static final int TRACK_ON_DARK = -14791404;
    private static final int TRACK_OFF = -11119018;
    private static final int TRACK_OFF_LIGHT = -7697782;
    private static final int TRACK_OFF_DARK = -13882324;
    private static final int KNOB = -3750202;
    private static final int KNOB_LIGHT = -1;
    private static final int KNOB_DARK = -9671572;
    private static final int OUTLINE = -16777216;
    private static final int HOVER_OVERLAY = 687865855;
    private static final int SHADOW = 1073741824;
    private static final int KNOB_WIDTH = 16;
    private final BooleanSupplier current;
    private final Consumer<Boolean> onToggle;

    public ToggleSwitchWidget(int x, int y, int width, int height, Component narration, BooleanSupplier current, Consumer<Boolean> onToggle) {
        super(x, y, width, height, narration);
        this.current = current;
        this.onToggle = onToggle;
    }

    public boolean value() {
        return this.current.getAsBoolean();
    }

    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        boolean next = !this.value();
        this.onToggle.accept(next);
    }

    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        boolean on = this.value();
        int x = this.getX();
        int y = this.getY();
        int w = this.getWidth();
        int h = this.getHeight();
        int track = on ? -12810969 : -11119018;
        int trackLight = on ? -9451174 : -7697782;
        int trackDark = on ? -14791404 : -13882324;
        g.fill(x, y + 1, x + w, y + h + 1, 1073741824);
        g.fill(x, y, x + w, y + h, -16777216);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, track);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, trackLight);
        g.fill(x + 1, y + 1, x + 2, y + h - 1, trackLight);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, trackDark);
        g.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, trackDark);
        int knobX = on ? x + w - 16 - 2 : x + 2;
        int knobY = y + 2;
        int knobH = h - 4;
        g.fill(knobX, knobY, knobX + 16, knobY + knobH, -16777216);
        g.fill(knobX + 1, knobY + 1, knobX + 16 - 1, knobY + knobH - 1, -3750202);
        g.fill(knobX + 1, knobY + 1, knobX + 16 - 1, knobY + 2, -1);
        g.fill(knobX + 1, knobY + 1, knobX + 2, knobY + knobH - 1, -1);
        g.fill(knobX + 1, knobY + knobH - 2, knobX + 16 - 1, knobY + knobH - 1, -9671572);
        g.fill(knobX + 16 - 2, knobY + 1, knobX + 16 - 1, knobY + knobH - 1, -9671572);
        if (this.isHovered()) {
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 687865855);
        }

        if (!this.active) {
            g.fill(x, y, x + w, y + h, Integer.MIN_VALUE);
        }
    }

    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
