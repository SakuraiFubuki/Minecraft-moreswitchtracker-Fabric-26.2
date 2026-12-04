package com.heishandashu.moreswitches.client.ui;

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
    public static final int PREFERRED_HEIGHT = 18;
    public static final int PREFERRED_WIDTH = 44;
    private static final int KNOB_WIDTH = 18;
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
        this.onToggle.accept(!this.value());
    }

    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean on = this.value();
        int x = this.getX();
        int y = this.getY();
        int width = this.getWidth();
        int height = this.getHeight();
        int track = on ? -12810969 : -11119018;
        int trackLight = on ? -9451174 : -7697782;
        int trackDark = on ? -14791404 : -13882324;
        graphics.fill(x, y + 1, x + width, y + height + 1, 1073741824);
        graphics.fill(x, y, x + width, y + height, -16777216);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, track);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, trackLight);
        graphics.fill(x + 1, y + 1, x + 2, y + height - 1, trackLight);
        graphics.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, trackDark);
        graphics.fill(x + width - 2, y + 1, x + width - 1, y + height - 1, trackDark);
        int knobWidth = Math.min(18, width - 4);
        int knobX = on ? x + width - knobWidth - 2 : x + 2;
        int knobY = y + 2;
        int knobHeight = height - 4;
        graphics.fill(knobX, knobY, knobX + knobWidth, knobY + knobHeight, -16777216);
        graphics.fill(knobX + 1, knobY + 1, knobX + knobWidth - 1, knobY + knobHeight - 1, -3750202);
        graphics.fill(knobX + 1, knobY + 1, knobX + knobWidth - 1, knobY + 2, -1);
        graphics.fill(knobX + 1, knobY + 1, knobX + 2, knobY + knobHeight - 1, -1);
        graphics.fill(knobX + 1, knobY + knobHeight - 2, knobX + knobWidth - 1, knobY + knobHeight - 1, -9671572);
        graphics.fill(knobX + knobWidth - 2, knobY + 1, knobX + knobWidth - 1, knobY + knobHeight - 1, -9671572);
        if (this.isHovered()) {
            graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 687865855);
        }

        if (!this.active) {
            graphics.fill(x, y, x + width, y + height, Integer.MIN_VALUE);
        }
    }

    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
