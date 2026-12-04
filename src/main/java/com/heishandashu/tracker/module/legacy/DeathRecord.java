package com.heishandashu.tracker.module.legacy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class DeathRecord {
    private final String id;
    private final UUID playerUuid;
    private final String playerName;
    private final Identifier dimension;
    private final BlockPos pos;
    private final long deathGameTime;
    private final Component cause;
    private final long collectUntilGameTime;
    private final Map<UUID, TrackedDrop> drops = new LinkedHashMap<>();
    private int remainingTicks = 6000;
    private boolean announced;
    private boolean finished;
    private int retentionTicks = 36000;

    public DeathRecord(
        String id, UUID playerUuid, String playerName, Identifier dimension, BlockPos pos, long deathGameTime, Component cause, long collectTicks
    ) {
        this.id = id;
        this.playerUuid = playerUuid;
        this.playerName = playerName;
        this.dimension = dimension;
        this.pos = pos;
        this.deathGameTime = deathGameTime;
        this.cause = cause;
        this.collectUntilGameTime = deathGameTime + collectTicks;
    }

    public String id() {
        return this.id;
    }

    public UUID playerUuid() {
        return this.playerUuid;
    }

    public String playerName() {
        return this.playerName;
    }

    public Identifier dimension() {
        return this.dimension;
    }

    public BlockPos pos() {
        return this.pos;
    }

    public long deathGameTime() {
        return this.deathGameTime;
    }

    public Component cause() {
        return this.cause;
    }

    public long collectUntilGameTime() {
        return this.collectUntilGameTime;
    }

    public Map<UUID, TrackedDrop> drops() {
        return this.drops;
    }

    public List<TrackedDrop> dropList() {
        return List.copyOf(this.drops.values());
    }

    public void addDrop(TrackedDrop drop) {
        this.drops.put(drop.uuid(), drop);
    }

    public int remainingTicks() {
        return this.remainingTicks;
    }

    public void remainingTicks(int remainingTicks) {
        this.remainingTicks = remainingTicks;
    }

    public boolean announced() {
        return this.announced;
    }

    public void announced(boolean announced) {
        this.announced = announced;
    }

    public boolean finished() {
        return this.finished;
    }

    public void finished(boolean finished) {
        this.finished = finished;
    }

    public int retentionTicks() {
        return this.retentionTicks;
    }

    public void retentionTicks(int retentionTicks) {
        this.retentionTicks = retentionTicks;
    }

    public boolean allDropsGone() {
        if (this.drops.isEmpty()) {
            return false;
        } else {
            for (TrackedDrop drop : this.drops.values()) {
                if (drop.stillInWorld()) {
                    return false;
                }
            }

            return true;
        }
    }
}
