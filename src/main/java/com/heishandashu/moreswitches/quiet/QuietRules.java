package com.heishandashu.moreswitches.quiet;

import com.heishandashu.moreswitches.config.ModSettings;

public final class QuietRules {
    private QuietRules() {
    }

    public static boolean skipResourcePackWarning() {
        return ModSettings.get().isEnabled("resource_pack_warning_off");
    }

    public static boolean suppressCampfireSmoke() {
        return ModSettings.get().isEnabled("campfire_smoke_off");
    }

    public static boolean suppressTutorial() {
        return ModSettings.get().isEnabled("tutorial_off");
    }
}
