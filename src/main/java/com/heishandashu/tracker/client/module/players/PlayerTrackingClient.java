package com.heishandashu.tracker.client.module.players;

import com.heishandashu.tracker.client.module.ClientTrackerModule;
import com.heishandashu.tracker.net.PlayerTrackNetworking;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class PlayerTrackingClient implements ClientTrackerModule {
    private boolean registered;

    @Override
    public String id() {
        return "player_tracking";
    }

    @Override
    public void registerClient() {
        if (!this.registered) {
            this.registered = true;
            ClientPlayNetworking.registerGlobalReceiver(
                PlayerTrackNetworking.PositionPayload.TYPE, (payload, context) -> context.client().execute(() -> PlayerHighlightState.acceptPositions(payload))
            );
            ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
                PlayerHighlightState.tick();
                pushWatchList(client);
            });
            PlayerHighlightRenderer.register();
            PlayerHighlightHud.register();
        }
    }

    private static void pushWatchList(Minecraft minecraft) {
        if (PlayerHighlightState.watchDirty() && minecraft.getConnection() != null && minecraft.level != null) {
            if (!ClientPlayNetworking.canSend(PlayerTrackNetworking.WatchPayload.TYPE)) {
                PlayerHighlightState.watchSent();
            } else {
                ClientPlayNetworking.send(new PlayerTrackNetworking.WatchPayload(PlayerHighlightState.watchIds()));
                PlayerHighlightState.watchSent();
            }
        }
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (!enabled) {
            PlayerHighlightState.clear();
        }
    }
}
