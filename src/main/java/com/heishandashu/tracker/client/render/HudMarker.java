package com.heishandashu.tracker.client.render;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class HudMarker {
    private HudMarker() {
    }

    public static void square(GuiGraphicsExtractor graphics, int centerX, int centerY, int radius, int color) {
        int left = centerX - radius;
        int right = centerX + radius;
        int top = centerY - radius;
        int bottom = centerY + radius;
        graphics.fill(left, top, right, top + 1, color);
        graphics.fill(left, bottom - 1, right, bottom, color);
        graphics.fill(left, top, left + 1, bottom, color);
        graphics.fill(right - 1, top, right, bottom, color);
    }

    public static void dot(GuiGraphicsExtractor graphics, int centerX, int centerY, int half, int color) {
        graphics.fill(centerX - half, centerY - half, centerX + half, centerY + half, color);
    }

    public static void mark(GuiGraphicsExtractor graphics, int centerX, int centerY, int radius, int color) {
        square(graphics, centerX, centerY, radius, color);
        dot(graphics, centerX, centerY, Math.max(1, radius / 4), color);
    }

    public static void centeredText(GuiGraphicsExtractor graphics, Font font, String text, int centerX, int y, int width, int height, int color) {
        int textWidth = font.width(text);
        int x = Math.max(2, Math.min(Math.max(2, width - textWidth - 2), centerX - textWidth / 2));
        int clampedY = Math.max(2, Math.min(Math.max(2, height - 9 - 2), y));
        graphics.text(font, text, x, clampedY, color, true);
    }
}
