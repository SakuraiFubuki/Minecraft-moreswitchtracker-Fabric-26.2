package com.heishandashu.tracker.client.module.traders;

import com.heishandashu.tracker.net.TraderNetworking;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class TraderState {
    public static final int HIGHLIGHT_TICKS = 12000;
    private static final Map<UUID, TraderNetworking.TraderSnap> TRADERS = new LinkedHashMap<>();
    private static final Map<UUID, Integer> HIGHLIGHTS = new LinkedHashMap<>();
    private static int clientTicks;

    private TraderState() {
    }

    public static void accept(TraderNetworking.TraderListPayload payload) {
        for (TraderNetworking.TraderSnap snap : payload.traders()) {
            if (snap.justDetected() && !TRADERS.containsKey(snap.uuid())) {
                TraderSounds.playSpawnAlert();
            }
        }

        TRADERS.clear();

        for (TraderNetworking.TraderSnap snapx : payload.traders()) {
            TRADERS.put(snapx.uuid(), snapx);
        }

        HIGHLIGHTS.keySet().removeIf(uuid -> !TRADERS.containsKey(uuid));
    }

    public static void tick() {
        clientTicks++;
        HIGHLIGHTS.entrySet().removeIf(entry -> clientTicks >= entry.getValue());
    }

    public static List<TraderNetworking.TraderSnap> traders() {
        return new ArrayList<>(TRADERS.values());
    }

    public static boolean highlight(UUID uuid) {
        if (!TRADERS.containsKey(uuid)) {
            return false;
        } else {
            HIGHLIGHTS.put(uuid, clientTicks + 12000);
            return true;
        }
    }

    public static boolean isHighlighted(UUID uuid) {
        return HIGHLIGHTS.containsKey(uuid);
    }

    public static int highlightRemaining(UUID uuid) {
        Integer until = HIGHLIGHTS.get(uuid);
        return until == null ? 0 : Math.max(0, until - clientTicks);
    }

    public static void clear() {
        TRADERS.clear();
        HIGHLIGHTS.clear();
    }

    public static Vec3 position(TraderNetworking.TraderSnap snap) {
        Entity entity = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(snap.uuid());
        return entity != null ? entity.position().add(0.0, entity.getBbHeight() + 0.4, 0.0) : new Vec3(snap.x(), snap.y() + 2.4, snap.z());
    }

    public static double distance(TraderNetworking.TraderSnap snap) {
        return Minecraft.getInstance().player == null ? Double.MAX_VALUE : Minecraft.getInstance().player.position().distanceTo(position(snap));
    }

    public static String clock(int ticks) {
        int totalSeconds = Math.max(0, ticks) / 20;
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }
}
