package com.heishandashu.tracker.module.persistent;

import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.PickedMobNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class PersistentMobTrackingModule implements TrackerModule {
    @Override
    public String id() {
        return "persistent_mob_tracking";
    }

    @Override
    public boolean defaultEnabled() {
        return false;
    }

    public static boolean isActive() {
        return TrackerModules.isEnabled("persistent_mob_tracking");
    }

    @Override
    public void registerCommon() {
        PayloadTypeRegistry.clientboundPlay().register(PickedMobNetworking.PickedMobListPayload.TYPE, PickedMobNetworking.PickedMobListPayload.STREAM_CODEC);
    }

    @Override
    public void registerServer() {
        PickedMobTracker.init();
    }
}
