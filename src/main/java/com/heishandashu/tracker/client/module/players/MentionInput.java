package com.heishandashu.tracker.client.module.players;

import com.heishandashu.tracker.module.TrackerModules;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public final class MentionInput {
    private static final int[] KEY_UP = new int[]{265, 1073741906};
    private static final int[] KEY_DOWN = new int[]{264, 1073741905};
    private static final int[] KEY_TAB = new int[]{258, 9};
    private static final int[] KEY_ENTER = new int[]{257, 13};
    private static final int[] KEY_ENTER_KEYPAD = new int[]{335, 1073741912};

    private MentionInput() {
    }

    private static boolean matches(KeyEvent event, int[] codes) {
        // 26.2 的 KeyEvent 是 record(key, scancode, modifiers)，key() 即 GLFW 键码；
        // 26.3 改用 SDL 输入后新增 keycode()/shortcutKey()。下面的数组同时收录了 GLFW 与 SDL
        // 两套常量，因此在 26.2 上只比对 key() 即可命中。
        int primary = event.key();

        for (int code : codes) {
            if (primary == code) {
                return true;
            }
        }

        return false;
    }

    public static MentionInput.State state(Screen screen) {
        if (!TrackerModules.isEnabled("player_tracking")) {
            return null;
        } else if (screen.getFocused() instanceof EditBox input) {
            MentionSuggestions.Token token = MentionSuggestions.tokenAt(input.getValue(), input.getCursorPosition());
            if (token == null) {
                return null;
            } else {
                List<MentionSuggestions.Suggestion> matches = MentionSuggestions.matches(token.query());
                if (matches.isEmpty()) {
                    return null;
                } else {
                    MentionSuggestions.syncSelection(token.query(), matches.size());
                    return new MentionInput.State(input, token, matches, MentionSuggestions.selected());
                }
            }
        } else {
            return null;
        }
    }

    public static void draw(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        MentionInput.State state = state(screen);
        if (state != null) {
            Font font = Minecraft.getInstance().font;
            MentionPopup.draw(graphics, font, state.input(), state.matches(), state.selected(), mouseX, mouseY);
        }
    }

    public static boolean keyPressed(Screen screen, KeyEvent event) {
        MentionInput.State state = state(screen);
        if (state == null) {
            return false;
        } else if (matches(event, KEY_DOWN)) {
            MentionSuggestions.move(1, state.matches().size());
            return true;
        } else if (matches(event, KEY_UP)) {
            MentionSuggestions.move(-1, state.matches().size());
            return true;
        } else if (matches(event, KEY_TAB)) {
            MentionSuggestions.move(1, state.matches().size());
            return true;
        } else if (!matches(event, KEY_ENTER) && !matches(event, KEY_ENTER_KEYPAD)) {
            return false;
        } else {
            complete(state, state.matches().get(state.selected()), true);
            return true;
        }
    }

    public static boolean mouseClicked(Screen screen, MouseButtonEvent event) {
        MentionInput.State state = state(screen);
        if (state == null) {
            return false;
        } else {
            int rows = MentionPopup.visibleRows(state.input(), state.matches().size());
            int row = MentionPopup.rowAt(state.input(), rows, event.x(), event.y());
            if (row >= 0 && row < state.matches().size()) {
                complete(state, state.matches().get(row), true);
                return true;
            } else {
                return false;
            }
        }
    }

    private static void complete(MentionInput.State state, MentionSuggestions.Suggestion suggestion, boolean highlight) {
        EditBox input = state.input();
        String completed = MentionSuggestions.completedText(input.getValue(), state.token(), suggestion);
        if (completed != null) {
            input.setValue(completed);
            input.setCursorPosition(MentionSuggestions.completedCursor(state.token(), suggestion));
        }

        if (highlight) {
            AtMentionHandler.highlightNow(suggestion.name());
        }

        MentionSuggestions.reset();
    }

    public record State(EditBox input, MentionSuggestions.Token token, List<MentionSuggestions.Suggestion> matches, int selected) {
    }
}
