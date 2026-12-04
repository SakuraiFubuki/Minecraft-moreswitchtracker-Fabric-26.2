package com.heishandashu.moreswitches.config;

import java.util.Locale;

public enum OutlineColorStyle {
    VANILLA("vanilla", -11010079),
    LIME("lime", -6561238),
    ORANGE("orange", -30177),
    PURPLE("purple", -4825857);

    private final String id;
    private final int argb;

    private OutlineColorStyle(String id, int argb) {
        this.id = id;
        this.argb = argb;
    }

    public String id() {
        return this.id;
    }

    public int argb() {
        return this.argb;
    }

    public boolean overridesVanilla() {
        return this != VANILLA;
    }

    public OutlineColorStyle next() {
        OutlineColorStyle[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }

    public static OutlineColorStyle byId(String raw) {
        if (raw == null) {
            return VANILLA;
        } else {
            String value = raw.trim().toLowerCase(Locale.ROOT);

            for (OutlineColorStyle style : values()) {
                if (style.id.equals(value)) {
                    return style;
                }
            }

            return VANILLA;
        }
    }
}
