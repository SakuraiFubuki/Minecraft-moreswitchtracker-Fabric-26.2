package com.heishandashu.tracker.client.module;

import com.heishandashu.tracker.client.module.coords.CustomCoordTrackingClient;
import com.heishandashu.tracker.client.module.elite.EliteMobTrackingClient;
import com.heishandashu.tracker.client.module.gateway.EndGatewayTrackingClient;
import com.heishandashu.tracker.client.module.lag.LagSourceTrackingClient;
import com.heishandashu.tracker.client.module.legacy.LegacyTrackingClient;
import com.heishandashu.tracker.client.module.persistent.PersistentMobTrackingClient;
import com.heishandashu.tracker.client.module.players.PlayerTrackingClient;
import com.heishandashu.tracker.client.module.relations.RelationTrackingClient;
import com.heishandashu.tracker.client.module.traders.TraderTrackingClient;
import com.heishandashu.tracker.module.TrackerModules;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ClientTrackerModules {
    private static final Map<String, ClientTrackerModule> BY_ID = new LinkedHashMap<>();
    private static final List<ClientTrackerModule> ORDERED = new ArrayList<>();
    private static boolean registered;

    private ClientTrackerModules() {
    }

    public static void registerAll() {
        if (!registered) {
            registered = true;
            register(new LegacyTrackingClient());
            register(new PlayerTrackingClient());
            register(new TraderTrackingClient());
            register(new PersistentMobTrackingClient());
            register(new LagSourceTrackingClient());
            register(new EliteMobTrackingClient());
            register(new EndGatewayTrackingClient());
            register(new RelationTrackingClient());
            register(new CustomCoordTrackingClient());
        }
    }

    private static void register(ClientTrackerModule module) {
        if (BY_ID.putIfAbsent(module.id(), module) != null) {
            throw new IllegalStateException("duplicate tracker client module id: " + module.id());
        } else {
            ORDERED.add(module);
        }
    }

    public static List<ClientTrackerModule> all() {
        return Collections.unmodifiableList(ORDERED);
    }

    public static void initializeClient() {
        for (ClientTrackerModule module : ORDERED) {
            module.registerClient();
        }

        for (ClientTrackerModule module : ORDERED) {
            module.onEnabledChanged(TrackerModules.isEnabled(module.id()));
        }
    }

    public static void notifyEnabledChanged(String id, boolean enabled) {
        ClientTrackerModule module = BY_ID.get(id);
        if (module != null) {
            module.onEnabledChanged(enabled);
        }
    }
}
