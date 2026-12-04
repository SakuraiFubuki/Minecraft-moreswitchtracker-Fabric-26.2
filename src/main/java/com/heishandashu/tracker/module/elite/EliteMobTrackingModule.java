package com.heishandashu.tracker.module.elite;

import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;

public final class EliteMobTrackingModule implements TrackerModule {
    public static final float ELITE_MIN_HEALTH = 100.0F;
    public static final double ELITE_HEALTH_RATIO = 3.0;
    public static final double OVERHEAD_RANGE = 30.0;

    @Override
    public String id() {
        return "elite_mob_tracking";
    }

    @Override
    public boolean defaultEnabled() {
        return false;
    }

    public static boolean isActive() {
        return TrackerModules.isEnabled("elite_mob_tracking");
    }
}
