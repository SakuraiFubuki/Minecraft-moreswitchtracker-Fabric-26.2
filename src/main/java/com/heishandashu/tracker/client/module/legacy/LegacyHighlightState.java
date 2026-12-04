package com.heishandashu.tracker.client.module.legacy;

import com.heishandashu.tracker.net.DtpNetworking;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;

public final class LegacyHighlightState {
    private static final Map<String, DtpNetworking.DeathSnap> SNAPSHOTS = new LinkedHashMap<>();
    private static String activeId;

    private LegacyHighlightState() {
    }

    public static void accept(DtpNetworking.LegacySyncPayload payload) {
        SNAPSHOTS.clear();

        for (DtpNetworking.DeathSnap snap : payload.deaths()) {
            SNAPSHOTS.put(snap.id(), snap);
        }

        if (activeId != null && !SNAPSHOTS.containsKey(activeId)) {
            activeId = null;
        }
    }

    public static void tick() {
    }

    public static boolean show(String id) {
        if (!SNAPSHOTS.containsKey(id)) {
            return false;
        } else {
            activeId = id;
            return true;
        }
    }

    public static void hide() {
        activeId = null;
    }

    public static boolean hasAnything() {
        return !SNAPSHOTS.isEmpty();
    }

    public static DtpNetworking.DeathSnap active() {
        return activeId == null ? null : SNAPSHOTS.get(activeId);
    }

    public static boolean isVisible(DtpNetworking.DeathSnap snap) {
        return snap != null && snap.id().equals(activeId);
    }

    public static Collection<DtpNetworking.DeathSnap> all() {
        return List.copyOf(SNAPSHOTS.values());
    }

    public static List<String> ids() {
        return new ArrayList<>(SNAPSHOTS.keySet());
    }

    public static boolean isCurrentDimension(DtpNetworking.DeathSnap snap) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level != null && snap != null) {
            Identifier here = level.dimension().identifier();
            return here.toString().equals(snap.dimension());
        } else {
            return false;
        }
    }
}
