package com.heishandashu.tracker.module.lag;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map.Entry;

public final class LagAggregator {
    public static final int WINDOW_TICKS = 600;
    private static final Long2ObjectOpenHashMap<LagAggregator.Group> ENTITIES = new Long2ObjectOpenHashMap();
    private static final Long2ObjectOpenHashMap<LagAggregator.Group> BLOCK_ENTITIES = new Long2ObjectOpenHashMap();
    private static final Long2ObjectOpenHashMap<LagAggregator.Group> CHUNKS = new Long2ObjectOpenHashMap();
    private static final IdentityHashMap<Object, Integer> DIMENSION_IDS = new IdentityHashMap<>();
    private static final List<Object> DIMENSIONS = new ArrayList<>();

    private LagAggregator() {
    }

    public static int dimensionId(Object dimension) {
        Integer id = DIMENSION_IDS.get(dimension);
        if (id != null) {
            return id;
        } else {
            int next = DIMENSIONS.size();
            DIMENSION_IDS.put(dimension, next);
            DIMENSIONS.add(dimension);
            return next;
        }
    }

    public static Object dimension(int id) {
        return id >= 0 && id < DIMENSIONS.size() ? DIMENSIONS.get(id) : null;
    }

    private static long pack(int dimensionId, int chunkX, int chunkZ) {
        return (dimensionId & 65535L) << 48 | (chunkX & 16777215L) << 24 | chunkZ & 16777215L;
    }

    public static void record(String kind, int dimensionId, int chunkX, int chunkZ, String typeId, long nanos, int x, int y, int z) {
        Long2ObjectOpenHashMap<LagAggregator.Group> map = mapFor(kind);
        if (map != null) {
            long key = pack(dimensionId, chunkX, chunkZ);
            LagAggregator.Group group = (LagAggregator.Group)map.get(key);
            if (group == null) {
                group = new LagAggregator.Group();
                map.put(key, group);
            }

            group.add(typeId == null ? "unknown" : typeId, nanos, x, y, z);
        }
    }

    private static Long2ObjectOpenHashMap<LagAggregator.Group> mapFor(String kind) {
        return switch (kind) {
            case "entity" -> ENTITIES;
            case "block_entity" -> BLOCK_ENTITIES;
            case "chunk" -> CHUNKS;
            default -> null;
        };
    }

    public static long totalNanos() {
        long total = 0L;

        for (Long2ObjectOpenHashMap<LagAggregator.Group> map : List.of(ENTITIES, BLOCK_ENTITIES, CHUNKS)) {
            ObjectIterator var4 = map.values().iterator();

            while (var4.hasNext()) {
                LagAggregator.Group group = (LagAggregator.Group)var4.next();
                total += group.nanos;
            }
        }

        return total;
    }

    public static List<LagAggregator.HotSpot> top(int limit) {
        long attributed = Math.max(1L, totalNanos());
        List<LagAggregator.HotSpot> spots = new ArrayList<>();
        collect(spots, "entity", ENTITIES, attributed);
        collect(spots, "block_entity", BLOCK_ENTITIES, attributed);
        collect(spots, "chunk", CHUNKS, attributed);
        spots.sort(Comparator.comparingDouble(LagAggregator.HotSpot::millisPerTick).reversed());
        return spots.size() <= limit ? spots : spots.subList(0, limit);
    }

    private static void collect(List<LagAggregator.HotSpot> out, String kind, Long2ObjectOpenHashMap<LagAggregator.Group> map, long attributed) {
        double perTickDivisor = Math.max(1, LagProfiler.sampledTicks());
        ObjectIterator var7 = map.entrySet().iterator();

        while (var7.hasNext()) {
            Entry<Long, LagAggregator.Group> entry = (Entry<Long, LagAggregator.Group>)var7.next();
            Long key = entry.getKey();
            LagAggregator.Group group = entry.getValue();
            if (key != null && group != null) {
                long packed = key;
                out.add(
                    new LagAggregator.HotSpot(
                        kind,
                        dimension((int)(packed >>> 48 & 65535L)),
                        (int)(packed >> 24 & 16777215L),
                        (int)(packed & 16777215L),
                        group.lastX,
                        group.lastY,
                        group.lastZ,
                        dominantType(group),
                        concurrentCount(group, perTickDivisor),
                        group.nanos,
                        group.nanos / 1000000.0 / perTickDivisor,
                        group.nanos * 100.0 / attributed
                    )
                );
            }
        }
    }

    private static int concurrentCount(LagAggregator.Group group, double sampledTicks) {
        return Math.max(1, (int)Math.round(group.count / sampledTicks));
    }

    public static int groupCount() {
        return ENTITIES.size() + BLOCK_ENTITIES.size() + CHUNKS.size();
    }

    public static List<LagAggregator.TypeTotal> topTypes(int limit) {
        HashMap<String, long[]> totals = new HashMap<>();
        accumulate(totals, "entity", ENTITIES);
        accumulate(totals, "block_entity", BLOCK_ENTITIES);
        accumulate(totals, "chunk", CHUNKS);
        long attributed = Math.max(1L, totalNanos());
        double divisor = Math.max(1, LagProfiler.sampledTicks());
        List<LagAggregator.TypeTotal> out = new ArrayList<>(totals.size());

        for (Entry<String, long[]> entry : totals.entrySet()) {
            String key = entry.getKey();
            long[] slot = entry.getValue();
            if (key != null && slot != null) {
                int split = key.indexOf(124);
                String kind = split < 0 ? "" : key.substring(0, split);
                String typeId = split < 0 ? key : key.substring(split + 1);
                out.add(
                    new LagAggregator.TypeTotal(
                        kind, typeId, Math.max(1, (int)Math.round(slot[1] / divisor)), slot[0] / 1000000.0 / divisor, slot[0] * 100.0 / attributed
                    )
                );
            }
        }

        out.sort(Comparator.comparingDouble(LagAggregator.TypeTotal::millisPerTick).reversed());
        return out.size() <= limit ? out : out.subList(0, limit);
    }

    private static void accumulate(HashMap<String, long[]> totals, String kind, Long2ObjectOpenHashMap<LagAggregator.Group> map) {
        ObjectIterator var3 = map.values().iterator();

        while (var3.hasNext()) {
            LagAggregator.Group group = (LagAggregator.Group)var3.next();
            if (group != null) {
                for (Entry<String, long[]> entry : group.byType.entrySet()) {
                    long[] sample = entry.getValue();
                    if (sample != null && entry.getKey() != null) {
                        String key = kind + "|" + entry.getKey();
                        long[] slot = totals.get(key);
                        if (slot == null) {
                            slot = new long[2];
                            totals.put(key, slot);
                        }

                        slot[0] += sample[0];
                        slot[1] += sample[1];
                    }
                }
            }
        }
    }

    private static String dominantType(LagAggregator.Group group) {
        String best = null;
        long bestNanos = -1L;

        for (Entry<String, long[]> entry : group.byType.entrySet()) {
            long[] slot = entry.getValue();
            if (slot != null && slot[0] > bestNanos) {
                bestNanos = slot[0];
                best = entry.getKey();
            }
        }

        return best == null ? "unknown" : best;
    }

    public static void reset() {
        ENTITIES.clear();
        BLOCK_ENTITIES.clear();
        CHUNKS.clear();
    }

    private static final class Group {
        long nanos;
        int count;
        int lastX;
        int lastY;
        int lastZ;
        final HashMap<String, long[]> byType = new HashMap<>();

        void add(String typeId, long nanos, int x, int y, int z) {
            this.nanos += nanos;
            this.count++;
            this.lastX = x;
            this.lastY = y;
            this.lastZ = z;
            long[] slot = this.byType.get(typeId);
            if (slot == null) {
                slot = new long[2];
                this.byType.put(typeId, slot);
            }

            slot[0] += nanos;
            slot[1]++;
        }
    }

    public record HotSpot(
        String kind,
        Object dimension,
        int chunkX,
        int chunkZ,
        int x,
        int y,
        int z,
        String typeId,
        int count,
        long nanos,
        double millisPerTick,
        double shareOfAttributed
    ) {
    }

    public record TypeTotal(String kind, String typeId, int count, double millisPerTick, double shareOfAttributed) {
    }
}
