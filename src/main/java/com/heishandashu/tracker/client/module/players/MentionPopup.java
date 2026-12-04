package com.heishandashu.tracker.client.module.players;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public final class MentionPopup {
    public static final int ROW_HEIGHT = 12;
    public static final int WIDTH = 140;
    private static final int BACKGROUND = -267382768;
    private static final int BORDER = -12961222;
    private static final int SELECTED_BACKGROUND = 1090519039;
    private static final int TEXT_COLOR = -2039584;
    private static final int SELECTED_TEXT_COLOR = -1;
    private static final int HINT_COLOR = -7303024;

    private MentionPopup() {
    }

    public static int visibleRows(EditBox input, int matchCount) {
        int fit = Math.max(1, (input.getY() - 4) / 12);
        return Math.min(Math.min(fit, 8), matchCount);
    }

    public static int left(EditBox input) {
        return input.getX();
    }

    public static int top(EditBox input, int rows) {
        return input.getY() - rows * 12 - 1;
    }

    public static int rowAt(EditBox input, int rows, double mouseX, double mouseY) {
        int left = left(input);
        if (!(mouseX < left - 2) && !(mouseX > left + 140 + 2)) {
            int top = top(input, rows);
            if (!(mouseY < top - 2) && !(mouseY > top + rows * 12 + 2)) {
                int row = (int)((mouseY - top) / 12.0);
                if (row < 0) {
                    row = 0;
                }

                return row >= rows ? rows - 1 : row;
            } else {
                return -1;
            }
        } else {
            return -1;
        }
    }

    public static void draw(
        GuiGraphicsExtractor graphics, Font font, EditBox input, List<MentionSuggestions.Suggestion> matches, int selected, int mouseX, int mouseY
    ) {
        int rows = visibleRows(input, matches.size());
        int left = left(input);
        int top = top(input, rows);
        graphics.fill(left - 1, top - 1, left + 140 + 1, top + rows * 12 + 1, -267382768);
        graphics.fill(left - 1, top - 1, left + 140 + 1, top, -12961222);
        int hovered = rowAt(input, rows, mouseX, mouseY);

        for (int row = 0; row < rows; row++) {
            int rowY = top + row * 12;
            boolean active = row == selected || row == hovered;
            if (active) {
                graphics.fill(left - 1, rowY, left + 140 + 1, rowY + 12, 1090519039);
            }

            graphics.text(font, Component.literal(matches.get(row).name()), left + 3, rowY + 2, active ? -1 : -2039584);
        }

        graphics.text(font, Component.translatable("tracker.players.suggest.hint"), left + 3, top - 10, -7303024);
    }
}
