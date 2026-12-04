package com.heishandashu.tracker.client.module.relations;

import com.heishandashu.tracker.net.RelationNetworking;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class RelationState {
    private static final Map<String, RelationNetworking.RelationSnap> LINES = new LinkedHashMap<>();

    private RelationState() {
    }

    public static void accept(RelationNetworking.RelationListPayload payload) {
        LINES.clear();

        for (RelationNetworking.RelationSnap snap : payload.relations()) {
            LINES.put(key(snap), snap);
        }
    }

    public static List<RelationNetworking.RelationSnap> lines() {
        return new ArrayList<>(LINES.values());
    }

    public static void clear() {
        LINES.clear();
    }

    private static String key(RelationNetworking.RelationSnap snap) {
        return snap.kind() + "|" + snap.source() + "|" + snap.targetId();
    }

    public static int color(String kind) {
        return switch (kind) {
            case "villager_job", "zombie_aggro" -> -50384;
            case "villager_bed", "dragon_aggro" -> -12877066;
            default -> -1;
        };
    }

    public static boolean isLocal(UUID uuid) {
        return uuid != null;
    }
}
