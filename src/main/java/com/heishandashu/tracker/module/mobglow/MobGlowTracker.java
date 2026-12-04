package com.heishandashu.tracker.module.mobglow;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.module.TrackerModules;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

public final class MobGlowTracker {
    private static final Map<UUID, Long> LIT = new HashMap<>();
    private static final Set<UUID> OURS = new HashSet<>();
    private static int scanTimer;
    private static boolean initialized;
    private static boolean warned;
    private static boolean glowingVerified;
    private static MinecraftServer currentServer;

    private MobGlowTracker() {
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            ServerTickEvents.END_SERVER_TICK.register(MobGlowTracker::serverTick);
        }
    }

    public static void clearAll(MinecraftServer server) {
        MinecraftServer target = server != null ? server : currentServer;
        if (target != null) {
            for (ServerLevel level : target.getAllLevels()) {
                for (UUID uuid : OURS) {
                    Entity entity = level.getEntity(uuid);
                    if (entity != null) {
                        entity.setGlowingTag(false);
                    }
                }
            }
        }

        LIT.clear();
        OURS.clear();
    }

    private static void serverTick(MinecraftServer server) {
        currentServer = server;
        long now = server.getTickCount();
        expireDue(server, now);
        if (TrackerModules.isEnabled("mob_glow_tracking")) {
            if (++scanTimer >= 10) {
                scanTimer = 0;

                try {
                    scan(server, now);
                } catch (Throwable var4) {
                    if (!warned) {
                        warned = true;
                        TrackerMod.LOGGER.warn("[tracker] mob glow scan failed; will keep retrying", var4);
                    }
                }
            }
        }
    }

    private static void expireDue(MinecraftServer server, long now) {
        Iterator<Entry<UUID, Long>> it = LIT.entrySet().iterator();

        while (it.hasNext()) {
            Entry<UUID, Long> entry = it.next();
            if (entry.getValue() <= now) {
                UUID uuid = entry.getKey();
                it.remove();
                Entity entity = findEntity(server, uuid);
                if (entity != null && OURS.remove(uuid)) {
                    entity.setGlowingTag(false);
                } else {
                    OURS.remove(uuid);
                }
            }
        }
    }

    private static Entity findEntity(MinecraftServer server, UUID uuid) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity != null) {
                return entity;
            }
        }

        return null;
    }

    private static void scan(MinecraftServer server, long now) {
        int lit = 0;

        for (ServerLevel level : server.getAllLevels()) {
            if (!level.players().isEmpty()) {
                for (Mob mob : level.getEntities(
                    EntityTypeTest.forClass(Mob.class),
                    searchBox(),
                    candidate -> candidate instanceof Enemy && candidate.isAlive() && !candidate.isRemoved() && withinAnyPlayer(level, candidate)
                )) {
                    light(mob, now);
                    lit++;
                }
            }
        }

        if (lit > 0 && now % 60L < 10L) {
            int outOfRange = Math.max(0, LIT.size() - lit);
            TrackerMod.LOGGER
                .info(
                    "[tracker] mob glow: {} in range, {} total lit ({} out of range), outline active={}",
                    new Object[]{lit, LIT.size(), outOfRange, glowingVerified}
                );
        }
    }

    private static AABB searchBox() {
        double reach = 128.0;
        return new AABB(-3.0E7 - reach, -2048.0, -3.0E7 - reach, 3.0E7 + reach, 2048.0, 3.0E7 + reach);
    }

    private static boolean withinAnyPlayer(ServerLevel level, Mob mob) {
        double radiusSq = 16384.0;

        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(mob) <= radiusSq) {
                return true;
            }
        }

        return false;
    }

    private static void light(Mob mob, long now) {
        UUID uuid = mob.getUUID();
        Long expiry = LIT.get(uuid);
        if (expiry != null && expiry > now) {
            if (!mob.hasGlowingTag()) {
                mob.setGlowingTag(true);
                OURS.add(uuid);
            }

            if (!glowingVerified && mob.isCurrentlyGlowing()) {
                glowingVerified = true;
            }
        } else {
            mob.setGlowingTag(true);
            OURS.add(uuid);
            LIT.put(uuid, now + 2400L);
            if (!glowingVerified && mob.isCurrentlyGlowing()) {
                glowingVerified = true;
            }
        }
    }
}
