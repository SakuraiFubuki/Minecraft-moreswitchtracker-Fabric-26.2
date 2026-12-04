package com.heishandashu.moreswitches.drop;

import com.heishandashu.moreswitches.config.ModSettings;

public final class DropKeyRule {
    private DropKeyRule() {
    }

    public static boolean blocksDrop() {
        return blocksDrop(isActive());
    }

    public static boolean blocksDrop(boolean switchOn) {
        return switchOn;
    }

    public static boolean isActive() {
        return ModSettings.get().isEnabled("drop_key_lock");
    }
}
