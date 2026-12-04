package com.heishandashu.moreswitches.light;

import com.heishandashu.moreswitches.config.ModSettings;

public final class LightPreviewRule {
    private LightPreviewRule() {
    }

    public static boolean previewEnabled() {
        return ModSettings.get().isEnabled("light_preview");
    }

    public static boolean movingLightEnabled() {
        return ModSettings.get().isEnabled("moving_light");
    }

    public static boolean anyEnabled() {
        return previewEnabled() || movingLightEnabled();
    }

    public static boolean isLightSource(int emission) {
        return emission > 0;
    }

    public static int addedLight(int emission, double distance) {
        return !isLightSource(emission) ? 0 : LightFalloff.levelAt(emission, distance);
    }
}
