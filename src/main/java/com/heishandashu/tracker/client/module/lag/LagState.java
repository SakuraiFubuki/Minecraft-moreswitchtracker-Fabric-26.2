package com.heishandashu.tracker.client.module.lag;

import com.heishandashu.tracker.net.LagNetworking;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

public final class LagState {
    public static final int HIGHLIGHT_TICKS = 12000;
    private static final Map<Integer, LagNetworking.LagSnap> SPOTS = new LinkedHashMap<>();
    private static final Map<Integer, LagState.Spot> HIGHLIGHTS = new LinkedHashMap<>();
    private static int clientTicks;

    private LagState() {
    }

    public static void accept(LagNetworking.LagListPayload payload) {
        SPOTS.clear();

        for (LagNetworking.LagSnap snap : payload.spots()) {
            SPOTS.put(snap.id(), snap);
        }
    }

    public static void tick() {
        clientTicks++;
        HIGHLIGHTS.entrySet().removeIf(entry -> clientTicks >= entry.getValue().untilTick());
    }

    public static List<LagNetworking.LagSnap> spots() {
        return new ArrayList<>(SPOTS.values());
    }

    public static List<LagState.Spot> highlights() {
        return new ArrayList<>(HIGHLIGHTS.values());
    }

    public static boolean hasSpots() {
        return !SPOTS.isEmpty();
    }

    public static boolean highlight(int id) {
        LagNetworking.LagSnap snap = SPOTS.get(id);
        if (snap == null) {
            return false;
        } else {
            HIGHLIGHTS.put(id, new LagState.Spot(id, displayName(snap), snap.dimension(), snap.x(), snap.y(), snap.z(), clientTicks + 12000));
            return true;
        }
    }

    public static void clear() {
        SPOTS.clear();
        HIGHLIGHTS.clear();
    }

    public static String label(int id) {
        return String.format("#L%04d", id);
    }

    public static Component kind(String kind) {
        return Component.translatable("tracker.lag.kind." + kind);
    }

    public static String displayName(LagNetworking.LagSnap snap) {
        if ("chunk".equals(snap.kind())) {
            return "";
        } else {
            Identifier id = Identifier.tryParse(snap.typeId());
            if (id == null) {
                return snap.typeId();
            } else {
                if ("entity".equals(snap.kind())) {
                    EntityType<?> type = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.getValue(id);
                    if (type != null) {
                        return type.getDescription().getString();
                    }
                } else if ("block_entity".equals(snap.kind())) {
                    return Component.translatableWithFallback("block." + id.getNamespace() + "." + id.getPath(), snap.typeId()).getString();
                }

                return snap.typeId();
            }
        }
    }

    public static String dimension(String dimension) {
        Identifier id = Identifier.tryParse(dimension);
        return id == null
            ? dimension
            : Component.translatableWithFallback("tracker.dimension." + id.getNamespace() + "." + id.getPath(), dimension).getString();
    }

    public static String clock(int ticks) {
        int totalSeconds = Math.max(0, ticks) / 20;
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    public record Spot(int id, String name, String dimension, double x, double y, double z, int untilTick) {
        public int remaining() {
            return Math.max(0, this.untilTick - LagState.clientTicks);
        }
    }
}
