package com.heishandashu.tracker.module.lag;

import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.LagNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class LagSourceTrackingModule implements TrackerModule {
    @Override
    public String id() {
        return "lag_source_tracking";
    }

    @Override
    public boolean defaultEnabled() {
        return false;
    }

    public static boolean isActive() {
        return TrackerModules.isEnabled("lag_source_tracking");
    }

    @Override
    public void registerCommon() {
        PayloadTypeRegistry.clientboundPlay().register(LagNetworking.LagListPayload.TYPE, LagNetworking.LagListPayload.STREAM_CODEC);
    }

    @Override
    public void registerServer() {
        LagProfiler.init();
    }
}
