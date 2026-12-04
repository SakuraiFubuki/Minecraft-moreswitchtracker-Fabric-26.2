package com.heishandashu.moreswitches.config;

import java.util.Locale;

public enum HealthBarDisplay {
    OFF("off"),
    BAR("bar"),
    NUMBERS("numbers"),
    BOTH("both");

    private final String id;

    private HealthBarDisplay(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public boolean showsBar() {
        return this == BAR || this == BOTH;
    }

    public boolean showsNumbers() {
        return this == NUMBERS || this == BOTH;
    }

    public static HealthBarDisplay byId(String raw) {
        if (raw != null) {
            String value = raw.trim().toLowerCase(Locale.ROOT);

            for (HealthBarDisplay candidate : values()) {
                if (candidate.id.equals(value)) {
                    return candidate;
                }
            }
        }

        return OFF;
    }

    public HealthBarDisplay next() {
        return switch (this) {
            case OFF -> BAR;
            case BAR -> NUMBERS;
            case NUMBERS -> BOTH;
            case BOTH -> OFF;
        };
    }
}
