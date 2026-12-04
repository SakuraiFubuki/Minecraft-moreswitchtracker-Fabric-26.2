package com.heishandashu.moreswitches.client.ui;

import com.heishandashu.moreswitches.client.gui.FreeGuiScale;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class GuiScaleSlider extends AbstractSliderButton {
    private final float min;
    private final float max;
    private final GuiScaleSlider.Labeller labeller;
    private boolean held;
    private boolean released;

    public GuiScaleSlider(int x, int y, int width, int height, float min, float max, float initial, GuiScaleSlider.Labeller labeller) {
        super(x, y, width, height, Component.empty(), normalise(initial, min, max));
        this.min = min;
        this.max = max;
        this.labeller = labeller;
        this.updateMessage();
    }

    public float scale() {
        float raw = (float)(this.min + (this.max - this.min) * this.value);
        return Math.max(this.min, Math.min(FreeGuiScale.snap(raw), this.max));
    }

    public boolean dragging() {
        return this.held;
    }

    public boolean consumeRelease() {
        boolean value = this.released;
        this.released = false;
        return value;
    }

    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        this.held = true;
        this.released = false;
        super.onClick(event, doubleClick);
    }

    public void onRelease(MouseButtonEvent event) {
        this.held = false;
        this.released = true;
        super.onRelease(event);
    }

    public void setScaleQuietly(float scale) {
        this.value = normalise(scale, this.min, this.max);
        this.updateMessage();
    }

    protected void updateMessage() {
        this.setMessage(this.labeller.label(this.scale()));
    }

    protected void applyValue() {
    }

    private static double normalise(float scale, float min, float max) {
        if (max <= min) {
            return 0.0;
        } else {
            double value = ((double)scale - min) / ((double)max - min);
            return Math.max(0.0, Math.min(1.0, value));
        }
    }

    public interface Labeller {
        Component label(float var1);
    }
}
