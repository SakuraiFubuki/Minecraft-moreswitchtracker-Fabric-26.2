package com.heishandashu.tracker.module.gateway;

import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;

public final class EndGatewayTrackingModule implements TrackerModule {
    public static final int HIGHLIGHT_TICKS = 12000;
    public static final int SEARCH_CHUNKS = 16;

    @Override
    public String id() {
        return "end_gateway_tracking";
    }

    @Override
    public boolean defaultEnabled() {
        return false;
    }

    public static boolean isActive() {
        return TrackerModules.isEnabled("end_gateway_tracking");
    }
}
