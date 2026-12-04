package com.heishandashu.moreswitches.fullscreen;

import com.heishandashu.moreswitches.config.ModSettings;

public final class FullscreenKeyRule {
    private FullscreenKeyRule() {
    }

    public static boolean blocksToggle() {
        return blocksToggle(isActive());
    }

    public static boolean blocksToggle(boolean switchOn) {
        return switchOn;
    }

    public static boolean isActive() {
        return ModSettings.get().isEnabled("fullscreen_key_lock");
    }
}
