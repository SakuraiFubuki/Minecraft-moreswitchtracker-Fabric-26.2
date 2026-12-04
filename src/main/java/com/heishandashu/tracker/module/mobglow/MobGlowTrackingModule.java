package com.heishandashu.tracker.module.mobglow;

import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class MobGlowTrackingModule implements TrackerModule {
    public static final double RADIUS = 128.0;
    public static final int HIGHLIGHT_TICKS = 2400;
    public static final int SCAN_INTERVAL = 10;

    public static boolean isActive() {
        return TrackerModules.isEnabled("mob_glow_tracking");
    }

    @Override
    public String id() {
        return "mob_glow_tracking";
    }

    @Override
    public boolean defaultEnabled() {
        return false;
    }

    @Override
    public void registerServer() {
        MobGlowTracker.init();
        ServerLifecycleEvents.SERVER_STOPPING.register(MobGlowTracker::clearAll);
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (!enabled) {
            MobGlowTracker.clearAll(null);
        }
    }
}
