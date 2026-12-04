package com.heishandashu.tracker.client.module.relations;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.RelationNetworking;
import java.util.UUID;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.BeforeGizmos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class RelationRenderer {
    private static boolean warned;
    private static long lastFrameNanos;

    private static int framePersistenceMillis() {
        long now = System.nanoTime();
        long delta = lastFrameNanos == 0L ? 16000000L : now - lastFrameNanos;
        lastFrameNanos = now;
        return (int)Math.max(1L, Math.min(50L, delta / 2000000L));
    }

    private RelationRenderer() {
    }

    public static void register() {
        LevelRenderEvents.BEFORE_GIZMOS.register((BeforeGizmos)context -> {
            Minecraft minecraft = Minecraft.getInstance();
            ClientLevel level = minecraft.level;
            if (level != null && !RelationState.lines().isEmpty()) {
                try {
                    draw(level);
                } catch (Throwable var4) {
                    if (!warned) {
                        warned = true;
                        TrackerMod.LOGGER.warn("[tracker] relation rays could not draw", var4);
                    }
                }
            }
        });
    }

    private static void draw(ClientLevel level) {
        String dimension = level.dimension().identifier().toString();
        UUID chosenDragon = nearestDragonSource(level, dimension);
        int persist = framePersistenceMillis();

        for (RelationNetworking.RelationSnap line : RelationState.lines()) {
            if (line.dimension().equals(dimension) && enabled(line.kind()) && (!"dragon_aggro".equals(line.kind()) || line.source().equals(chosenDragon))) {
                Vec3 from = endpoint(level, line.source(), line.sx(), line.sy(), line.sz(), true);
                Vec3 to = line.targetId().isEmpty()
                    ? new Vec3(line.tx(), line.ty(), line.tz())
                    : endpoint(level, uuid(line.targetId()), line.tx(), line.ty(), line.tz(), false);
                if (!(from.distanceToSqr(to) < 0.01)) {
                    Gizmos.line(from, to, RelationState.color(line.kind())).persistForMillis(persist);
                }
            }
        }
    }

    private static UUID nearestDragonSource(ClientLevel level, String dimension) {
        Vec3 eye = Minecraft.getInstance().player == null ? Vec3.ZERO : Minecraft.getInstance().player.getEyePosition();
        UUID best = null;
        double bestDistance = Double.MAX_VALUE;

        for (RelationNetworking.RelationSnap line : RelationState.lines()) {
            if ("dragon_aggro".equals(line.kind()) && line.dimension().equals(dimension)) {
                double distance = eye.distanceToSqr(line.sx(), line.sy(), line.sz());
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = line.source();
                }
            }
        }

        return best;
    }

    private static Vec3 endpoint(ClientLevel level, UUID uuid, double x, double y, double z, boolean isSource) {
        return (uuid == null ? null : level.getEntity(uuid)) instanceof LivingEntity living
            ? living.position().add(0.0, isSource ? living.getBbHeight() * 0.6 : living.getBbHeight() * 0.5, 0.0)
            : new Vec3(x, y, z);
    }

    private static UUID uuid(String raw) {
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException var2) {
            return null;
        }
    }

    private static boolean enabled(String kind) {
        return switch (kind) {
            case "villager_bed", "villager_job" -> TrackerModules.isEnabled("villager_poi_tracking");
            case "zombie_aggro" -> TrackerModules.isEnabled("zombie_aggro_tracking");
            case "dragon_aggro" -> TrackerModules.isEnabled("dragon_aggro_tracking");
            default -> false;
        };
    }

    static Component describe(String kind) {
        return Component.translatable("tracker.relation." + kind);
    }
}
