package com.heishandashu.tracker.module.persistent;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.net.PickedMobNetworking;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class PickedMobTracker {
    private static final int SYNC_INTERVAL = 20;
    private static final int MAX_RECORDS = 512;
    private static final int MAX_SYNCED = 64;
    private static final Map<UUID, PickedMobRecord> RECORDS = new LinkedHashMap<>();
    private static int nextId = 1;
    private static int syncTimer;
    private static boolean initialized;

    private PickedMobTracker() {
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            ServerTickEvents.END_SERVER_TICK.register(PickedMobTracker::serverTick);
        }
    }

    public static void onPickup(Mob mob, ServerLevel level, ItemEntity item) {
        if (PersistentMobTrackingModule.isActive()) {
            ItemStack picked = item.getItem();
            if (!picked.isEmpty()) {
                PickedMobRecord existing = RECORDS.get(mob.getUUID());
                if (existing != null) {
                    existing.refreshStack(picked);
                    existing.refresh(mob.blockPosition(), level.getGameTime());
                } else {
                    if (nextId > 99999) {
                        nextId = 1;
                    }

                    PickedMobRecord record = new PickedMobRecord(nextId++, mob, picked, level.getGameTime());
                    RECORDS.put(record.uuid(), record);

                    while (RECORDS.size() > 512) {
                        UUID oldest = RECORDS.keySet().iterator().next();
                        RECORDS.remove(oldest);
                    }

                    TrackerMod.LOGGER
                        .info(
                            "[tracker] picked-mob: {} {} took {} x{} at {} {}",
                            new Object[]{
                                record.label(),
                                mob.getType().toShortString(),
                                picked.getHoverName().getString(),
                                picked.getCount(),
                                record.dimension(),
                                record.pos().toShortString()
                            }
                        );
                    PickedMobReport.report(level.getServer(), sorted());
                }
            }
        }
    }

    private static void serverTick(MinecraftServer server) {
        if (!RECORDS.isEmpty() && PersistentMobTrackingModule.isActive()) {
            if (++syncTimer >= 20) {
                syncTimer = 0;
                refreshPositions(server);
                broadcast(server);
            }
        }
    }

    private static void refreshPositions(MinecraftServer server) {
        for (PickedMobRecord record : RECORDS.values()) {
            ServerLevel level = levelOf(server, record);
            if (level != null && level.getEntity(record.uuid()) instanceof Mob mob) {
                record.refresh(mob.blockPosition(), level.getGameTime());
            }
        }
    }

    private static void broadcast(MinecraftServer server) {
        List<PickedMobNetworking.PickedMobSnap> snaps = new ArrayList<>();
        List<PickedMobRecord> ordered = sorted();

        for (int i = ordered.size() - 1; i >= 0 && snaps.size() < 64; i--) {
            snaps.add(ordered.get(i).snapshot());
        }

        PickedMobNetworking.PickedMobListPayload payload = new PickedMobNetworking.PickedMobListPayload(snaps);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static List<PickedMobRecord> sorted() {
        List<PickedMobRecord> list = new ArrayList<>(RECORDS.values());
        list.sort(Comparator.comparingInt(PickedMobRecord::id));
        return list;
    }

    public static Collection<PickedMobRecord> all() {
        return List.copyOf(RECORDS.values());
    }

    private static ServerLevel levelOf(MinecraftServer server, PickedMobRecord record) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.dimension().identifier().equals(record.dimension())) {
                return level;
            }
        }

        return null;
    }
}
