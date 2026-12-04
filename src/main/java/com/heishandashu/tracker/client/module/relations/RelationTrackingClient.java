package com.heishandashu.tracker.client.module.relations;

import com.heishandashu.tracker.client.module.ClientTrackerModule;
import com.heishandashu.tracker.module.relations.RelationModules;
import com.heishandashu.tracker.net.RelationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class RelationTrackingClient implements ClientTrackerModule {
    private boolean registered;

    @Override
    public String id() {
        return "villager_poi_tracking";
    }

    @Override
    public void registerClient() {
        if (!this.registered) {
            this.registered = true;
            ClientPlayNetworking.registerGlobalReceiver(
                RelationNetworking.RelationListPayload.TYPE, (payload, context) -> context.client().execute(() -> RelationState.accept(payload))
            );
            RelationRenderer.register();
        }
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (!enabled && !RelationModules.zombieAggroActive() && !RelationModules.dragonAggroActive()) {
            RelationState.clear();
        }
    }
}
