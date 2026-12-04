package com.heishandashu.tracker.client.module.persistent;

import com.heishandashu.tracker.net.PickedMobNetworking;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

public final class PickedMobHighlightState {
    public static final int HIGHLIGHT_TICKS = 12000;
    private static final Map<Integer, PickedMobNetworking.PickedMobSnap> RECORDS = new LinkedHashMap<>();
    private static final Map<UUID, PickedMobHighlightState.Highlight> HIGHLIGHTS = new LinkedHashMap<>();
    private static int clientTicks;

    private PickedMobHighlightState() {
    }

    public static void accept(PickedMobNetworking.PickedMobListPayload payload) {
        RECORDS.clear();

        for (PickedMobNetworking.PickedMobSnap snap : payload.mobs()) {
            RECORDS.put(snap.id(), snap);
        }
    }

    public static void tick() {
        clientTicks++;
        HIGHLIGHTS.entrySet().removeIf(entry -> clientTicks >= entry.getValue().untilTick());
    }

    public static boolean highlight(int id) {
        PickedMobNetworking.PickedMobSnap snap = RECORDS.get(id);
        if (snap == null) {
            return false;
        } else {
            HIGHLIGHTS.put(snap.uuid(), new PickedMobHighlightState.Highlight(id, snap.uuid(), displayName(snap), clientTicks + 12000));
            return true;
        }
    }

    public static List<PickedMobHighlightState.Highlight> highlights() {
        return new ArrayList<>(HIGHLIGHTS.values());
    }

    public static boolean hasRecords() {
        return !RECORDS.isEmpty();
    }

    public static void clear() {
        RECORDS.clear();
        HIGHLIGHTS.clear();
    }

    public static Vec3 position(PickedMobNetworking.PickedMobSnap snap) {
        if (Minecraft.getInstance().level != null) {
            Entity entity = Minecraft.getInstance().level.getEntity(snap.uuid());
            if (entity != null) {
                return entity.position().add(0.0, entity.getBbHeight() * 0.6, 0.0);
            }
        }

        return new Vec3(snap.x(), snap.y() + 0.9, snap.z());
    }

    public static PickedMobNetworking.PickedMobSnap record(UUID uuid) {
        for (PickedMobNetworking.PickedMobSnap snap : RECORDS.values()) {
            if (snap.uuid().equals(uuid)) {
                return snap;
            }
        }

        return null;
    }

    public static String displayName(PickedMobNetworking.PickedMobSnap snap) {
        if (snap.customName() != null && !snap.customName().isEmpty()) {
            return snap.customName();
        } else {
            Identifier typeId = Identifier.tryParse(snap.typeId());
            EntityType<?> type = typeId == null ? null : (EntityType)BuiltInRegistries.ENTITY_TYPE.getValue(typeId);
            return type == null ? snap.typeId() : type.getDescription().getString();
        }
    }

    public static Component itemName(PickedMobNetworking.PickedMobSnap snap) {
        Identifier itemId = Identifier.tryParse(snap.itemId());
        Item item = itemId == null ? null : (Item)BuiltInRegistries.ITEM.getValue(itemId);
        return (Component)(item == null ? Component.literal(snap.itemId()) : item.getDefaultInstance().getHoverName());
    }

    public static String dimension(PickedMobNetworking.PickedMobSnap snap) {
        Identifier id = Identifier.tryParse(snap.dimension());
        return id == null
            ? snap.dimension()
            : Component.translatableWithFallback("tracker.dimension." + id.getNamespace() + "." + id.getPath(), snap.dimension()).getString();
    }

    public record Highlight(int id, UUID uuid, String name, int untilTick) {
        public int remaining() {
            return Math.max(0, this.untilTick - PickedMobHighlightState.clientTicks);
        }
    }
}
