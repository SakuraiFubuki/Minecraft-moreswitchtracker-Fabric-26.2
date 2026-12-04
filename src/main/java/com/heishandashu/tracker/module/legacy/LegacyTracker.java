package com.heishandashu.tracker.module.legacy;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.net.DtpNetworking;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public final class LegacyTracker {
    public static final int DESPAWN_TICKS = 6000;
    private static final int COLLECT_TICKS = 40;
    private static final int SYNC_INTERVAL = 20;
    private static final double COLLECT_RADIUS = 6.0;
    public static final int RETENTION_TICKS = 36000;
    private static final Map<String, DeathRecord> DEATHS = new LinkedHashMap<>();
    private static final Map<UUID, TrackedDrop> DROPS = new HashMap<>();
    private static int nextId = 1;
    private static int syncTimer;
    private static boolean syncSentSomething;
    private static boolean initialized;
    private static MinecraftServer currentServer;

    private LegacyTracker() {
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            ServerLivingEntityEvents.AFTER_DEATH.register(LegacyTracker::afterDeath);
            ServerTickEvents.END_SERVER_TICK.register(LegacyTracker::serverTick);
        }
    }

    private static void afterDeath(LivingEntity entity, DamageSource source) {
        if (LegacyTrackingModule.isActive() && entity instanceof ServerPlayer player) {
            ServerLevel id = player.level();
            if (id instanceof ServerLevel) {
                String var10 = "D" + nextId++;
                Identifier dimension = id.dimension().identifier();
                BlockPos pos = player.blockPosition();
                Component cause = DamageCauseNames.shortName(source);
                DeathRecord record = new DeathRecord(var10, player.getUUID(), player.getName().getString(), dimension, pos, id.getGameTime(), cause, 40L);
                DEATHS.put(var10, record);
                MutableComponent coordinates = Component.literal("[" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "]")
                    .withStyle(
                        Style.EMPTY
                            .withColor(5635925)
                            .withBold(true)
                            .withClickEvent(new RunCommand("/tracker show " + var10))
                            .withHoverEvent(new ShowText(Component.translatable("tracker.legacy.death.click_hint")))
                    );
                player.sendSystemMessage(Component.translatable("tracker.legacy.death.header", new Object[]{cause}));
                player.sendSystemMessage(Component.translatable("tracker.legacy.death.coords", new Object[]{coordinates}));
                TrackerMod.LOGGER.info("[tracker] legacy: death {} in {} at {} tracked", new Object[]{var10, dimension, pos});
            }
        }
    }

    private static void serverTick(MinecraftServer server) {
        currentServer = server;
        boolean active = LegacyTrackingModule.isActive();
        if (!DEATHS.isEmpty()) {
            Iterator<Entry<String, DeathRecord>> it = DEATHS.entrySet().iterator();

            while (it.hasNext()) {
                DeathRecord record = it.next().getValue();
                ServerLevel level = levelOf(server, record.dimension());
                if (level == null) {
                    it.remove();
                    clearDrops(record);
                } else {
                    if (active) {
                        if (level.getGameTime() <= record.collectUntilGameTime()) {
                            collectDrops(level, record);
                        }

                        updateDrops(level, record);
                        if (!record.announced() && record.drops().isEmpty() && level.getGameTime() > record.collectUntilGameTime()) {
                            record.announced(true);
                            ServerPlayer owner = ownerOf(record);
                            if (owner != null) {
                                owner.sendSystemMessage(Component.translatable("tracker.legacy.death.no_drops"));
                            }
                        }
                    }

                    boolean itemsSettled = record.allDropsGone() || record.drops().isEmpty() && record.announced();
                    if (itemsSettled && !record.finished()) {
                        if (active) {
                            printFinalSummary(record);
                        }

                        record.finished(true);
                    }

                    if (record.retentionTicks() <= 0) {
                        it.remove();
                        clearDrops(record);
                    }
                }
            }
        }

        if (DEATHS.isEmpty()) {
            if (syncSentSomething) {
                syncToClients(server);
                syncSentSomething = false;
            }
        } else {
            if (active && ++syncTimer >= 20) {
                syncTimer = 0;
                syncToClients(server);
            }
        }
    }

    private static void collectDrops(ServerLevel level, DeathRecord record) {
        BlockPos pos = record.pos();
        AABB area = new AABB(pos).inflate(6.0);
        UUID ownerUuid = record.playerUuid();
        List<ItemEntity> fresh = level.getEntitiesOfClass(ItemEntity.class, area, itemx -> {
            if (itemx.getAge() <= 40 && !DROPS.containsKey(itemx.getUUID())) {
                Entity owner = itemx.getOwner();
                return owner == null || owner.getUUID().equals(ownerUuid);
            } else {
                return false;
            }
        });

        for (ItemEntity item : fresh) {
            TrackedDrop drop = new TrackedDrop(item.getUUID(), item.getItem());
            drop.entityId(item.getId());
            drop.entity(item);
            record.addDrop(drop);
            DROPS.put(item.getUUID(), drop);
        }

        if (!fresh.isEmpty()) {
            TrackerMod.LOGGER
                .info("[tracker] legacy: death {} tracked {} more drop(s), {} in total", new Object[]{record.id(), fresh.size(), record.drops().size()});
        }
    }

    private static void updateDrops(ServerLevel level, DeathRecord record) {
        int remaining = record.remainingTicks();
        boolean loaded = level.isLoaded(record.pos());
        if (loaded) {
            remaining = Math.max(0, remaining - 1);
            record.retentionTicks(Math.max(0, record.retentionTicks() - 1));
        }

        Map<UUID, ItemEntity> nearby = null;

        for (TrackedDrop drop : record.dropList()) {
            if (drop.stillInWorld()) {
                ItemEntity item = drop.entity();
                if (item == null || item.isRemoved()) {
                    item = null;
                    if (level.getEntity(drop.uuid()) instanceof ItemEntity foundItem) {
                        item = foundItem;
                    } else {
                        if (nearby == null) {
                            nearby = scanNear(level, record);
                        }

                        item = nearby.get(drop.uuid());
                    }
                }

                if (item != null) {
                    drop.entity(item);
                    drop.entityId(item.getId());
                    drop.state(TrackedDrop.State.ALIVE);
                    drop.lastAge(item.getAge());
                } else {
                    drop.state(TrackedDrop.State.PAUSED);
                }
            }
        }

        record.remainingTicks(Math.max(0, remaining));
    }

    private static Map<UUID, ItemEntity> scanNear(ServerLevel level, DeathRecord record) {
        AABB area = new AABB(record.pos()).inflate(10.0);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, area, itemx -> true);
        Map<UUID, ItemEntity> byUuid = new HashMap<>(items.size() * 2);

        for (ItemEntity item : items) {
            byUuid.put(item.getUUID(), item);
        }

        return byUuid;
    }

    public static void onDropDamaged(ItemEntity item, DamageSource source) {
        TrackedDrop drop = DROPS.get(item.getUUID());
        if (drop != null && drop.stillInWorld()) {
            drop.detail(DamageCauseNames.shortName(source));
        }
    }

    public static void onDropTakenByMob(ItemEntity item, Entity mob) {
        TrackedDrop drop = DROPS.get(item.getUUID());
        if (drop != null && drop.stillInWorld()) {
            drop.state(TrackedDrop.State.TAKEN_BY_MOB);
            drop.detail(DamageCauseNames.pickerName(mob));
            report(recordOf(drop), drop, "tracker.legacy.drop.taken_by_mob");
        }
    }

    public static void onDropTakenByPlayer(ItemEntity item, Player player) {
        TrackedDrop drop = DROPS.get(item.getUUID());
        if (drop != null && drop.stillInWorld()) {
            drop.state(TrackedDrop.State.TAKEN_BY_PLAYER);
            drop.detail(player.getDisplayName());
            report(recordOf(drop), drop, "tracker.legacy.drop.taken_by_player");
        }
    }

    public static void onMergeResolved(ItemEntity self, ItemEntity other) {
        if (self.isRemoved() != other.isRemoved()) {
            ItemEntity absorbed = self.isRemoved() ? self : other;
            ItemEntity survivor = self.isRemoved() ? other : self;
            TrackedDrop drop = DROPS.get(absorbed.getUUID());
            if (drop != null && drop.stillInWorld()) {
                drop.state(TrackedDrop.State.MERGED);
                drop.detail(survivor.getItem().getHoverName());
                DROPS.remove(absorbed.getUUID());
                TrackerMod.LOGGER
                    .info(
                        "[tracker] legacy: drop {} x{} merged into {} (tracking follows the survivor)",
                        new Object[]{drop.stack().getHoverName().getString(), drop.stack().getCount(), survivor.getItem().getHoverName().getString()}
                    );
            }
        }
    }

    public static void onDropRemoved(ItemEntity item, RemovalReason reason) {
        TrackedDrop drop = DROPS.get(item.getUUID());
        if (drop != null && drop.stillInWorld()) {
            DeathRecord record = recordOf(drop);
            int age = Math.max(item.getAge(), drop.lastAge());
            switch (reason) {
                case UNLOADED_TO_CHUNK:
                    drop.state(TrackedDrop.State.PAUSED);
                    return;
                case UNLOADED_WITH_PLAYER:
                    drop.state(TrackedDrop.State.UNKNOWN);
                    break;
                case KILLED:
                    drop.state(drop.detail() != null ? TrackedDrop.State.DESTROYED : TrackedDrop.State.UNKNOWN);
                    break;
                case DISCARDED:
                case CHANGED_DIMENSION:
                    if (drop.state() == TrackedDrop.State.TAKEN_BY_MOB
                        || drop.state() == TrackedDrop.State.TAKEN_BY_PLAYER
                        || drop.state() == TrackedDrop.State.MERGED) {
                        DROPS.remove(item.getUUID());
                        return;
                    }

                    if (drop.detail() != null) {
                        drop.state(TrackedDrop.State.DESTROYED);
                    } else if (age >= 5980) {
                        drop.state(TrackedDrop.State.EXPIRED);
                    } else {
                        drop.state(TrackedDrop.State.UNKNOWN);
                    }
                    break;
                default:
                    drop.state(TrackedDrop.State.UNKNOWN);
            }

            TrackerMod.LOGGER
                .info(
                    "[tracker] legacy: drop {} x{} -> {} (reason={}, age={}, detail={})",
                    new Object[]{
                        drop.stack().getHoverName().getString(),
                        drop.stack().getCount(),
                        drop.state(),
                        reason,
                        age,
                        drop.detail() == null ? "-" : drop.detail().getString()
                    }
                );
            if (drop.state() == TrackedDrop.State.DESTROYED) {
                report(record, drop, "tracker.legacy.drop.destroyed");
            } else if (drop.state() == TrackedDrop.State.UNKNOWN) {
                report(record, drop, "tracker.legacy.drop.vanished");
            }

            DROPS.remove(item.getUUID());
        }
    }

    private static void report(DeathRecord record, TrackedDrop drop, String key) {
        if (record != null && !drop.reported()) {
            drop.reported(true);
            ServerPlayer owner = ownerOf(record);
            if (owner != null) {
                ItemStack stack = drop.stack();
                Component detail = (Component)(drop.detail() == null ? Component.translatable("tracker.cause.unknown") : drop.detail());
                owner.sendSystemMessage(Component.translatable(key, new Object[]{detail, stack.getHoverName(), stack.getCount()}));
            }
        }
    }

    private static void printFinalSummary(DeathRecord record) {
        ServerPlayer owner = ownerOf(record);
        if (owner != null) {
            List<TrackedDrop> expired = new ArrayList<>();

            for (TrackedDrop drop : record.dropList()) {
                if (drop.state() == TrackedDrop.State.EXPIRED) {
                    expired.add(drop);
                }
            }

            TrackerMod.LOGGER
                .info(
                    "[tracker] legacy: death {} finished -- {} drop(s): {} expired, {} destroyed, {} taken, {} merged, {} unknown, {} alive, {} paused (chunk unloaded)",
                    new Object[]{
                        record.id(),
                        record.drops().size(),
                        expired.size(),
                        count(record, TrackedDrop.State.DESTROYED),
                        count(record, TrackedDrop.State.TAKEN_BY_MOB) + count(record, TrackedDrop.State.TAKEN_BY_PLAYER),
                        count(record, TrackedDrop.State.MERGED),
                        count(record, TrackedDrop.State.UNKNOWN),
                        count(record, TrackedDrop.State.ALIVE),
                        count(record, TrackedDrop.State.PAUSED)
                    }
                );
            if (!expired.isEmpty()) {
                owner.sendSystemMessage(Component.translatable("tracker.legacy.expired.header"));

                for (TrackedDrop dropx : expired) {
                    ItemStack stack = dropx.stack();
                    owner.sendSystemMessage(Component.translatable("tracker.legacy.expired.line", new Object[]{stack.getHoverName(), stack.getCount()}));
                }
            }
        }
    }

    private static int count(DeathRecord record, TrackedDrop.State state) {
        int n = 0;

        for (TrackedDrop drop : record.dropList()) {
            if (drop.state() == state) {
                n++;
            }
        }

        return n;
    }

    private static void syncToClients(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            List<DtpNetworking.DeathSnap> snaps = new ArrayList<>();

            for (DeathRecord record : DEATHS.values()) {
                if (record.dimension().equals(level.dimension().identifier())) {
                    List<UUID> alive = new ArrayList<>();

                    for (TrackedDrop drop : record.dropList()) {
                        if (drop.stillInWorld()) {
                            alive.add(drop.uuid());
                        }
                    }

                    snaps.add(
                        new DtpNetworking.DeathSnap(
                            record.id(),
                            record.dimension().toString(),
                            record.pos().getX(),
                            record.pos().getY(),
                            record.pos().getZ(),
                            record.remainingTicks(),
                            alive
                        )
                    );
                }
            }

            DtpNetworking.LegacySyncPayload payload = new DtpNetworking.LegacySyncPayload(snaps);
            if (!snaps.isEmpty()) {
                syncSentSomething = true;
            }

            for (ServerPlayer player : level.players()) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    private static ServerLevel levelOf(MinecraftServer server, Identifier dimension) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.dimension().identifier().equals(dimension)) {
                return level;
            }
        }

        return null;
    }

    private static ServerPlayer ownerOf(DeathRecord record) {
        return currentServer == null ? null : currentServer.getPlayerList().getPlayer(record.playerUuid());
    }

    private static DeathRecord recordOf(TrackedDrop drop) {
        for (DeathRecord record : DEATHS.values()) {
            if (record.drops().containsKey(drop.uuid())) {
                return record;
            }
        }

        return null;
    }

    private static void clearDrops(DeathRecord record) {
        for (UUID uuid : record.drops().keySet()) {
            DROPS.remove(uuid);
        }

        record.drops().clear();
    }
}
