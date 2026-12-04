package com.heishandashu.tracker.module.lag;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.net.LagNetworking;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.StartTick;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public final class LagProfiler {
    private static final int SAMPLE_EVERY = 5;
    private static final int SAMPLES_PER_WINDOW = 120;
    private static final int REPORT_LIMIT = 5;
    private static final int TYPE_REPORT_LIMIT = 3;
    private static final long MAX_MEASUREMENT_NANOS = 500000000L;
    private static boolean reportFailed;
    private static final Map<String, Integer> SPOT_IDS = new HashMap<>();
    private static int nextSpotId = 1;
    private static long entityStart;
    private static long blockEntityStart;
    private static long chunkStart;
    private static int tickCounter;
    private static long windowStartMillis;
    private static int sampledTicks;
    private static boolean sampleThisTick;
    private static boolean initialized;

    private LagProfiler() {
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            ServerTickEvents.START_SERVER_TICK.register((StartTick)server -> beginTick());
            ServerTickEvents.END_SERVER_TICK.register(LagProfiler::endTick);
        }
    }

    public static int sampledTicks() {
        return sampledTicks;
    }

    private static void beginTick() {
        sampleThisTick = LagSourceTrackingModule.isActive() && tickCounter++ % 5 == 0;
        entityStart = 0L;
        blockEntityStart = 0L;
        chunkStart = 0L;
    }

    private static void endTick(MinecraftServer server) {
        if (sampleThisTick) {
            if (sampledTicks == 0) {
                windowStartMillis = System.currentTimeMillis();
            }

            sampledTicks++;
        }

        if (sampledTicks >= 120) {
            try {
                if (LagSourceTrackingModule.isActive()) {
                    report(server);
                }
            } catch (Throwable var5) {
                if (!reportFailed) {
                    reportFailed = true;
                    TrackerMod.LOGGER.error("[tracker] lag report failed -- measurement continues", var5);
                }
            } finally {
                LagAggregator.reset();
                sampledTicks = 0;
            }
        }
    }

    public static void entityStart() {
        if (sampleThisTick) {
            entityStart = System.nanoTime();
        }
    }

    public static void entityEnd(ServerLevel level, Entity entity) {
        if (sampleThisTick && entityStart != 0L) {
            long elapsed = System.nanoTime() - entityStart;
            entityStart = 0L;
            if (elapsed > 0L && elapsed <= 500000000L) {
                BlockPos pos = entity.blockPosition();
                LagAggregator.record(
                    "entity", dimensionId(level), pos.getX() >> 4, pos.getZ() >> 4, entityTypeId(entity.getType()), elapsed, pos.getX(), pos.getY(), pos.getZ()
                );
            }
        }
    }

    public static void blockEntityStart() {
        if (sampleThisTick) {
            blockEntityStart = System.nanoTime();
        }
    }

    public static void blockEntityEnd(TickingBlockEntity ticking, Level level) {
        if (sampleThisTick && blockEntityStart != 0L) {
            long elapsed = System.nanoTime() - blockEntityStart;
            blockEntityStart = 0L;
            if (elapsed > 0L && elapsed <= 500000000L && level != null) {
                BlockPos pos = ticking.getPos();
                LagAggregator.record(
                    "block_entity",
                    LagAggregator.dimensionId(level.dimension().identifier()),
                    pos.getX() >> 4,
                    pos.getZ() >> 4,
                    ticking.getType(),
                    elapsed,
                    pos.getX(),
                    pos.getY(),
                    pos.getZ()
                );
            }
        }
    }

    public static void chunkStart() {
        if (sampleThisTick) {
            chunkStart = System.nanoTime();
        }
    }

    public static void chunkEnd(ServerLevel level, LevelChunk chunk) {
        if (sampleThisTick && chunkStart != 0L) {
            long elapsed = System.nanoTime() - chunkStart;
            chunkStart = 0L;
            if (elapsed > 0L && elapsed <= 500000000L) {
                BlockPos pos = chunk.getPos().getWorldPosition();
                LagAggregator.record("chunk", dimensionId(level), pos.getX() >> 4, pos.getZ() >> 4, "chunk", elapsed, pos.getX(), pos.getY(), pos.getZ());
            }
        }
    }

    private static void report(MinecraftServer server) {
        List<LagAggregator.HotSpot> top = LagAggregator.top(5);
        if (!top.isEmpty()) {
            List<LagNetworking.LagSnap> snaps = new ArrayList<>(top.size());

            for (LagAggregator.HotSpot spot : top) {
                int id = idFor(spot);
                snaps.add(
                    new LagNetworking.LagSnap(
                        id,
                        spot.kind(),
                        spot.typeId(),
                        spot.count(),
                        String.valueOf(spot.dimension()),
                        spot.x(),
                        spot.y(),
                        spot.z(),
                        spot.millisPerTick(),
                        spot.shareOfAttributed()
                    )
                );
            }

            LagNetworking.LagListPayload payload = new LagNetworking.LagListPayload(snaps);

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                ServerPlayNetworking.send(player, payload);
            }

            double mspt = server.getAverageTickTimeNanos() / 1000000.0;
            long elapsedSeconds = windowStartMillis == 0L ? 0L : Math.max(1L, (System.currentTimeMillis() - windowStartMillis) / 1000L);
            Component header = Component.translatable("tracker.lag.header", new Object[]{Long.toString(elapsedSeconds), String.format("%.1f", mspt)});
            Component hint = Component.translatable("tracker.lag.hint_manual").withStyle(ChatFormatting.GRAY);
            TrackerMod.LOGGER
                .info(
                    "[tracker] lag: worst {} ({}) at {} {} -- {} ms/tick over {} s, {} groups",
                    new Object[]{
                        typeName(top.get(0)).getString(),
                        top.get(0).kind(),
                        top.get(0).dimension(),
                        top.get(0).x() + "," + top.get(0).y() + "," + top.get(0).z(),
                        String.format("%.2f", top.get(0).millisPerTick()),
                        elapsedSeconds,
                        LagAggregator.groupCount()
                    }
                );
            List<LagAggregator.TypeTotal> typeTotals = LagAggregator.topTypes(3);

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                player.sendSystemMessage(header);

                for (int i = 0; i < top.size(); i++) {
                    player.sendSystemMessage(line(top.get(i), snaps.get(i).id()));
                }

                if (!typeTotals.isEmpty()) {
                    player.sendSystemMessage(Component.translatable("tracker.lag.types_header").withStyle(ChatFormatting.GRAY));

                    for (LagAggregator.TypeTotal total : typeTotals) {
                        player.sendSystemMessage(
                            Component.translatable(
                                "tracker.lag.type_total",
                                new Object[]{
                                    typeLabel(total.kind(), total.typeId()),
                                    Integer.toString(total.count()),
                                    String.format("%.2f", total.millisPerTick()),
                                    String.format("%.1f", total.shareOfAttributed())
                                }
                            )
                        );
                    }
                }

                player.sendSystemMessage(hint);
            }
        }
    }

    private static int idFor(LagAggregator.HotSpot spot) {
        String key = spot.kind() + "|" + spot.dimension() + "|" + spot.chunkX() + "|" + spot.chunkZ() + "|" + spot.typeId();
        Integer existing = SPOT_IDS.get(key);
        if (existing != null) {
            return existing;
        } else {
            if (SPOT_IDS.size() > 512) {
                SPOT_IDS.clear();
            }

            int id = nextSpotId++;
            SPOT_IDS.put(key, id);
            return id;
        }
    }

    private static String entityTypeId(EntityType<?> type) {
        Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        return key == null ? "unknown" : key.toString();
    }

    private static Component line(LagAggregator.HotSpot spot, int id) {
        return Component.translatable(
            "tracker.lag.line",
            new Object[]{
                Component.literal(String.format("#L%04d", id)).withStyle(ChatFormatting.AQUA),
                kindLabel(spot.kind()),
                typeName(spot),
                Integer.toString(spot.count()),
                dimensionName(spot.dimension()),
                spot.x() + ", " + spot.y() + ", " + spot.z(),
                String.format("%.2f", spot.millisPerTick()),
                String.format("%.1f", spot.shareOfAttributed())
            }
        );
    }

    private static Component kindLabel(String kind) {
        return Component.translatable("tracker.lag.kind." + kind);
    }

    private static Component typeName(LagAggregator.HotSpot spot) {
        return (Component)("chunk".equals(spot.kind()) ? Component.empty() : typeLabel(spot.kind(), spot.typeId()));
    }

    private static Component typeLabel(String kind, String typeId) {
        if (typeId == null) {
            return Component.literal("unknown");
        } else if ("chunk".equals(kind)) {
            return Component.translatable("tracker.lag.kind.chunk");
        } else {
            Identifier identifier = Identifier.tryParse(typeId);
            if (identifier == null) {
                return Component.literal(typeId);
            } else {
                if ("entity".equals(kind)) {
                    EntityType<?> type = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.getValue(identifier);
                    if (type != null) {
                        return type.getDescription();
                    }
                } else if ("block_entity".equals(kind)) {
                    return Component.translatableWithFallback("block." + identifier.getNamespace() + "." + identifier.getPath(), typeId);
                }

                return Component.literal(typeId);
            }
        }
    }

    private static Component dimensionName(Object dimension) {
        return dimension instanceof Identifier id
            ? Component.translatableWithFallback("tracker.dimension." + id.getNamespace() + "." + id.getPath(), id.toString())
            : Component.literal(String.valueOf(dimension));
    }

    private static int dimensionId(ServerLevel level) {
        return LagAggregator.dimensionId(level.dimension().identifier());
    }
}
