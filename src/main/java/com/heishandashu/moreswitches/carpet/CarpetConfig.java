package com.heishandashu.moreswitches.carpet;

import java.util.ArrayList;
import java.util.List;

public final class CarpetConfig {
    public static final String RULE = "commandPlayer";
    public static final String VALUE_ALLOW = "true";
    public static final String VALUE_DEFAULT = "ops";

    private CarpetConfig() {
    }

    public static List<String> withRule(List<String> lines, String value) {
        List<String> out = new ArrayList<>(lines.size() + 1);
        boolean replaced = false;

        for (String line : lines) {
            if (isRuleLine(line)) {
                if (!replaced) {
                    out.add("commandPlayer " + value);
                    replaced = true;
                }
            } else {
                out.add(line);
            }
        }

        if (!replaced) {
            out.add("commandPlayer " + value);
        }

        return out;
    }

    public static boolean isRuleLine(String line) {
        String trimmed = line.strip();
        if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
            int space = indexOfWhitespace(trimmed);
            String name = space < 0 ? trimmed : trimmed.substring(0, space);
            return "commandPlayer".equals(name);
        } else {
            return false;
        }
    }

    public static String currentValue(List<String> lines) {
        for (String line : lines) {
            if (isRuleLine(line)) {
                String trimmed = line.strip();
                int space = indexOfWhitespace(trimmed);
                if (space >= 0 && space + 1 < trimmed.length()) {
                    return trimmed.substring(space + 1).strip();
                }

                return "";
            }
        }

        return null;
    }

    private static int indexOfWhitespace(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isWhitespace(text.charAt(i))) {
                return i;
            }
        }

        return -1;
    }
}
