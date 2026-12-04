package com.heishandashu.tracker.module;

import com.heishandashu.tracker.config.TrackerConfig;
import com.heishandashu.tracker.module.coords.CustomCoordTrackingModule;
import com.heishandashu.tracker.module.elite.EliteMobTrackingModule;
import com.heishandashu.tracker.module.gateway.EndGatewayTrackingModule;
import com.heishandashu.tracker.module.lag.LagSourceTrackingModule;
import com.heishandashu.tracker.module.legacy.LegacyTrackingModule;
import com.heishandashu.tracker.module.mobglow.MobGlowTrackingModule;
import com.heishandashu.tracker.module.persistent.PersistentMobTrackingModule;
import com.heishandashu.tracker.module.players.PlayerTrackingModule;
import com.heishandashu.tracker.module.relations.RelationModules;
import com.heishandashu.tracker.module.traders.WanderingTraderTrackingModule;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TrackerModules {
    private static final Map<String, TrackerModule> BY_ID = new LinkedHashMap<>();
    private static final List<TrackerModule> ORDERED = new ArrayList<>();
    private static boolean registered;

    private TrackerModules() {
    }

    public static void registerAll() {
        if (!registered) {
            registered = true;
            register(new LegacyTrackingModule());
            register(new PlayerTrackingModule());
            register(new WanderingTraderTrackingModule());
            register(new PersistentMobTrackingModule());
            register(new LagSourceTrackingModule());
            register(new EliteMobTrackingModule());
            register(new EndGatewayTrackingModule());
            register(new RelationModules.VillagerPoi());
            register(new RelationModules.ZombieAggro());
            register(new RelationModules.DragonAggro());
            register(new CustomCoordTrackingModule());
            register(new MobGlowTrackingModule());
        }
    }

    public static void register(TrackerModule module) {
        TrackerModule previous = BY_ID.putIfAbsent(module.id(), module);
        if (previous != null) {
            throw new IllegalStateException("duplicate tracker module id: " + module.id());
        } else {
            ORDERED.add(module);
        }
    }

    public static List<TrackerModule> all() {
        return Collections.unmodifiableList(ORDERED);
    }

    public static TrackerModule byId(String id) {
        return BY_ID.get(id);
    }

    public static boolean isEnabled(TrackerModule module) {
        return TrackerConfig.get().get(module.id(), module.defaultEnabled());
    }

    public static boolean isEnabled(String id) {
        TrackerModule module = BY_ID.get(id);
        return module != null && isEnabled(module);
    }

    public static boolean setEnabled(String id, boolean enabled) {
        TrackerModule module = BY_ID.get(id);
        if (module == null) {
            throw new IllegalArgumentException("unknown tracker module: " + id);
        } else {
            boolean changed = TrackerConfig.get().set(id, enabled);
            if (changed) {
                module.onEnabledChanged(enabled);
            }

            return enabled;
        }
    }

    public static void initializeCommon() {
        for (TrackerModule module : ORDERED) {
            TrackerConfig.get().ensureKnown(module.id(), module.defaultEnabled());
        }

        for (TrackerModule module : ORDERED) {
            module.registerCommon();
        }

        for (TrackerModule module : ORDERED) {
            module.onEnabledChanged(isEnabled(module));
        }
    }

    public static void initializeServer() {
        for (TrackerModule module : ORDERED) {
            module.registerServer();
        }
    }
}
