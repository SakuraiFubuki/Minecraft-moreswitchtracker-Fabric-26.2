package com.heishandashu.tracker.module.coords;

import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;

public final class CustomCoordTrackingModule implements TrackerModule {
    public static final String SAVED_COORD_KEY = "custom_coord_tracking.point";
    public static final double ANCHOR_DISTANCE = 12.0;
    public static final double NEAR_LIMIT = 24.0;

    @Override
    public String id() {
        return "custom_coord_tracking";
    }

    @Override
    public boolean defaultEnabled() {
        return false;
    }

    public static boolean isActive() {
        return TrackerModules.isEnabled("custom_coord_tracking");
    }
}
