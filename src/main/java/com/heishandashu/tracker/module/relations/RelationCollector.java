package com.heishandashu.tracker.module.relations;

import com.heishandashu.tracker.net.RelationNetworking;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.AABB;

public final class RelationCollector {
    private static final int SYNC_INTERVAL = 20;
    private static final double RADIUS = 64.0;
    private static final int MAX_RELATIONS = 512;
    private static boolean initialized;
    private static int timer;

    private RelationCollector() {
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            ServerTickEvents.END_SERVER_TICK.register(RelationCollector::tick);
        }
    }

    private static void tick(MinecraftServer server) {
        boolean villager = RelationModules.villagerPoiActive();
        boolean zombie = RelationModules.zombieAggroActive();
        boolean dragon = RelationModules.dragonAggroActive();
        if (villager || zombie || dragon) {
            if (++timer >= 20) {
                timer = 0;
                List<RelationNetworking.RelationSnap> out = new ArrayList<>();
                Set<String> seen = new HashSet<>();

                for (ServerLevel level : server.getAllLevels()) {
                    if (!level.players().isEmpty()) {
                        for (ServerPlayer player : level.players()) {
                            AABB box = player.getBoundingBox().inflate(64.0);
                            if (villager) {
                                for (Villager subject : level.getEntitiesOfClass(Villager.class, box)) {
                                    collectVillager(subject, out, seen);
                                }
                            }

                            if (zombie) {
                                for (Zombie subject : level.getEntitiesOfClass(Zombie.class, box)) {
                                    collectZombie(subject, out, seen);
                                }
                            }

                            if (dragon) {
                                for (EnderDragon subject : level.getEntitiesOfClass(EnderDragon.class, box)) {
                                    collectDragon(subject, level, out, seen);
                                }
                            }
                        }
                    }
                }

                if (out.size() > 512) {
                    out = out.subList(0, 512);
                }

                RelationNetworking.RelationListPayload payload = new RelationNetworking.RelationListPayload(out);

                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    ServerPlayNetworking.send(player, payload);
                }
            }
        }
    }

    private static void collectVillager(Villager villager, List<RelationNetworking.RelationSnap> out, Set<String> seen) {
        memory(villager, MemoryModuleType.HOME).ifPresent(global -> add("villager_bed", villager, global, "", out, seen));
        memory(villager, MemoryModuleType.JOB_SITE).ifPresent(global -> add("villager_job", villager, global, "", out, seen));
    }

    private static Optional<GlobalPos> memory(Villager villager, MemoryModuleType<GlobalPos> type) {
        try {
            return villager.getBrain().getMemory(type);
        } catch (RuntimeException var3) {
            return Optional.empty();
        }
    }

    private static void collectZombie(Zombie zombie, List<RelationNetworking.RelationSnap> out, Set<String> seen) {
        LivingEntity target = zombie.getTarget();
        if (target != null) {
            addAt("zombie_aggro", zombie, target, out, seen);
        }
    }

    private static void collectDragon(EnderDragon dragon, ServerLevel level, List<RelationNetworking.RelationSnap> out, Set<String> seen) {
        LivingEntity target = dragon.getTarget();
        if (target == null) {
            double best = Double.MAX_VALUE;

            for (ServerPlayer player : level.players()) {
                double distance = player.distanceToSqr(dragon);
                if (distance < best) {
                    best = distance;
                    target = player;
                }
            }
        }

        if (target != null) {
            addAt("dragon_aggro", dragon, target, out, seen);
        }
    }

    private static void add(String kind, LivingEntity source, GlobalPos target, String targetId, List<RelationNetworking.RelationSnap> out, Set<String> seen) {
        String dimension = source.level().dimension().identifier().toString();
        if (target.dimension().identifier().toString().equals(dimension)) {
            String key = kind + "|" + source.getUUID() + "|" + target.pos().asLong();
            if (seen.add(key)) {
                out.add(
                    new RelationNetworking.RelationSnap(
                        kind,
                        source.getUUID(),
                        dimension,
                        source.getX(),
                        source.getY(),
                        source.getZ(),
                        targetId,
                        target.pos().getX() + 0.5,
                        target.pos().getY() + 0.5,
                        target.pos().getZ() + 0.5
                    )
                );
            }
        }
    }

    private static void addAt(String kind, LivingEntity source, LivingEntity target, List<RelationNetworking.RelationSnap> out, Set<String> seen) {
        String dimension = source.level().dimension().identifier().toString();
        String key = kind + "|" + source.getUUID() + "|" + target.getUUID();
        if (seen.add(key)) {
            out.add(
                new RelationNetworking.RelationSnap(
                    kind,
                    source.getUUID(),
                    dimension,
                    source.getX(),
                    source.getY(),
                    source.getZ(),
                    target.getUUID().toString(),
                    target.getX(),
                    target.getY(),
                    target.getZ()
                )
            );
        }
    }
}
