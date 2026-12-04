package com.heishandashu.tracker.client.module.players;

import com.heishandashu.tracker.net.PlayerTrackNetworking;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.phys.Vec3;

public final class PlayerHighlightState {
    public static final int HIGHLIGHT_TICKS = 12000;
    private static final Map<UUID, PlayerHighlightState.Entry> ACTIVE = new LinkedHashMap<>();
    private static final Map<UUID, PlayerHighlightState.SyncedPosition> POSITIONS = new LinkedHashMap<>();
    private static int clientTicks;
    private static boolean watchDirty = true;

    private PlayerHighlightState() {
    }

    public static void tick() {
        clientTicks++;
        boolean changed = ACTIVE.entrySet().removeIf(entry -> clientTicks >= entry.getValue().untilTick());
        if (changed) {
            watchDirty = true;
        }
    }

    public static void highlight(UUID uuid, String name) {
        ACTIVE.put(uuid, new PlayerHighlightState.Entry(uuid, name, clientTicks + 12000));
        watchDirty = true;
    }

    public static Collection<PlayerHighlightState.Entry> active() {
        return List.copyOf(ACTIVE.values());
    }

    public static void clear() {
        if (!ACTIVE.isEmpty()) {
            watchDirty = true;
        }

        ACTIVE.clear();
        POSITIONS.clear();
    }

    public static void acceptPositions(PlayerTrackNetworking.PositionPayload payload) {
        for (PlayerTrackNetworking.Position position : payload.positions()) {
            POSITIONS.put(position.uuid(), new PlayerHighlightState.SyncedPosition(position.dimension(), new Vec3(position.x(), position.y(), position.z())));
        }
    }

    public static PlayerHighlightState.SyncedPosition position(UUID uuid) {
        return POSITIONS.get(uuid);
    }

    public static boolean watchDirty() {
        return watchDirty;
    }

    public static void watchSent() {
        watchDirty = false;
    }

    public static List<UUID> watchIds() {
        return new ArrayList<>(new LinkedHashSet<>(ACTIVE.keySet()));
    }

    public static int remaining(UUID uuid) {
        PlayerHighlightState.Entry entry = ACTIVE.get(uuid);
        return entry == null ? 0 : entry.remaining();
    }

    public static boolean sameDimension(PlayerHighlightState.SyncedPosition position, String clientDimension) {
        return position != null && position.dimension().equals(clientDimension);
    }

    public static Set<UUID> watchedIds() {
        return new LinkedHashSet<>(ACTIVE.keySet());
    }

    public record Entry(UUID uuid, String name, int untilTick) {
        public int remaining() {
            return Math.max(0, this.untilTick - PlayerHighlightState.clientTicks);
        }
    }

    public record SyncedPosition(String dimension, Vec3 pos) {
    }
}
