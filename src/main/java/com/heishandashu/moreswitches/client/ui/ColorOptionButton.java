package com.heishandashu.moreswitches.client.ui;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

final class ColorOptionButton extends AbstractWidget {
    private static final int BACKGROUND = -14803426;
    private static final int BACKGROUND_HOVER = -12961222;
    private static final int BORDER = -16777216;
    private static final int BORDER_SELECTED = -1;
    private static final int SWATCH_BORDER = -1073741824;
    private static final int TEXT = -3092272;
    private static final int TEXT_SELECTED = -1;
    private static final int SWATCH_SIZE = 12;
    private static final int SWATCH_INSET = 4;
    private static final int LABEL_INSET = 6;
    private final int swatchArgb;
    private final BooleanSupplier selected;
    private final Runnable onPress;

    ColorOptionButton(int x, int y, int width, int height, int swatchArgb, BooleanSupplier selected, Runnable onPress, Component narration) {
        super(x, y, width, height, narration);
        this.swatchArgb = swatchArgb;
        this.selected = selected;
        this.onPress = onPress;
    }

    private boolean drawsLabel() {
        return this.getWidth() >= 26 + Minecraft.getInstance().font.width(this.getMessage()) + 4;
    }

    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        this.onPress.run();
    }

    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean isSelected = this.selected.getAsBoolean();
        int x = this.getX();
        int y = this.getY();
        int width = this.getWidth();
        int height = this.getHeight();
        graphics.fill(x, y, x + width, y + height, -16777216);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, this.isHovered() ? -12961222 : -14803426);
        int swatchX = x + 4;
        int swatchY = y + (height - 12) / 2;
        graphics.fill(swatchX, swatchY, swatchX + 12, swatchY + 12, -1073741824);
        graphics.fill(swatchX + 1, swatchY + 1, swatchX + 12 - 1, swatchY + 12 - 1, this.swatchArgb);
        if (this.drawsLabel()) {
            int textX = swatchX + 12 + 6;
            int textY = y + (height - 8) / 2;
            graphics.text(Minecraft.getInstance().font, this.getMessage().getString(), textX, textY, isSelected ? -1 : -3092272);
        }

        if (isSelected) {
            graphics.fill(x, y, x + width, y + 1, -1);
            graphics.fill(x, y + height - 1, x + width, y + height, -1);
            graphics.fill(x, y, x + 1, y + height, -1);
            graphics.fill(x + width - 1, y, x + width, y + height, -1);
        }

        if (!this.active) {
            graphics.fill(x, y, x + width, y + height, Integer.MIN_VALUE);
        }
    }

    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
