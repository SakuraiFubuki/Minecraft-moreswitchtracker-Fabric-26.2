package com.heishandashu.tracker.module.players;

import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.PlayerTrackNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class PlayerTrackingModule implements TrackerModule {
    @Override
    public String id() {
        return "player_tracking";
    }

    @Override
    public boolean defaultEnabled() {
        return false;
    }

    public static boolean isActive() {
        return TrackerModules.isEnabled("player_tracking");
    }

    @Override
    public void registerCommon() {
        PayloadTypeRegistry.serverboundPlay().register(PlayerTrackNetworking.WatchPayload.TYPE, PlayerTrackNetworking.WatchPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlayerTrackNetworking.PositionPayload.TYPE, PlayerTrackNetworking.PositionPayload.STREAM_CODEC);
    }

    @Override
    public void registerServer() {
        PlayerWatchService.init();
    }
}
