package com.heishandashu.tracker.module.traders;

import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.TraderNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class WanderingTraderTrackingModule implements TrackerModule {
    public static final double OVERHEAD_RANGE = 30.0;

    @Override
    public String id() {
        return "wandering_trader_tracking";
    }

    @Override
    public boolean defaultEnabled() {
        return false;
    }

    public static boolean isActive() {
        return TrackerModules.isEnabled("wandering_trader_tracking");
    }

    @Override
    public void registerCommon() {
        PayloadTypeRegistry.clientboundPlay().register(TraderNetworking.TraderListPayload.TYPE, TraderNetworking.TraderListPayload.STREAM_CODEC);
    }

    @Override
    public void registerServer() {
        TraderTracker.init();
    }
}
