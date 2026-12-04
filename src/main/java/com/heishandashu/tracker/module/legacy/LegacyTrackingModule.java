package com.heishandashu.tracker.module.legacy;

import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.DtpNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class LegacyTrackingModule implements TrackerModule {
    @Override
    public String id() {
        return "legacy_tracking";
    }

    @Override
    public boolean defaultEnabled() {
        return true;
    }

    public static boolean isActive() {
        return TrackerModules.isEnabled("legacy_tracking");
    }

    @Override
    public void registerCommon() {
        PayloadTypeRegistry.clientboundPlay().register(DtpNetworking.LegacySyncPayload.TYPE, DtpNetworking.LegacySyncPayload.STREAM_CODEC);
    }

    @Override
    public void registerServer() {
        LegacyTracker.init();
    }
}
