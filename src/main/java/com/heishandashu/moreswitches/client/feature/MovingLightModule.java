package com.heishandashu.moreswitches.client.feature;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.client.ClientTickHook;
import com.heishandashu.moreswitches.client.light.ClientHeldLight;
import com.heishandashu.moreswitches.light.LightFalloff;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.Vec3;

public final class MovingLightModule implements ClientFeature {
    private static final int REBUILD_INTERVAL_TICKS = 2;
    private static final int STATIONARY_REFRESH_TICKS = 20;
    private static final String DEBUG_PROPERTY = "moreswitches.debugLight";
    private static final long REPORT_INTERVAL_MILLIS = 3000L;
    private static int bakedMeshes;
    private static int sampledMeshes;
    private static int dirtyRanges;
    private static long lastReport;
    private boolean active;
    private int cooldown;
    private BlockPos lastCentre;
    private int sameCentreTicks;

    public static void noteBakedMesh() {
        bakedMeshes++;
    }

    public static void noteSampled() {
        sampledMeshes++;
    }

    @Override
    public void register(String switchId) {
        this.active = this.enabled(switchId);
        MoreSwitchesMod.LOGGER.info("[{}] switch '{}' starts {}", new Object[]{"moreswitchtracker", "moving_light", this.active ? "on" : "off"});
        ClientTickHook.onEndTick(this::tick);
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (this.active != enabled) {
            this.active = enabled;
            this.lastCentre = null;
            this.cooldown = 0;
            MoreSwitchesMod.LOGGER.info("[{}] switch '{}' -> {}", new Object[]{"moreswitchtracker", "moving_light", enabled});
        }
    }

    private void tick(Minecraft client) {
        if (this.active && client.level != null && client.player != null) {
            Vec3 centre = ClientHeldLight.centre(client);
            int emission = ClientHeldLight.emission(client);
            if (centre != null && emission > 0) {
                if (this.cooldown > 0) {
                    this.cooldown--;
                } else {
                    BlockPos current = BlockPos.containing(centre);
                    if (current.equals(this.lastCentre)) {
                        this.sameCentreTicks++;
                        if (this.sameCentreTicks < 20) {
                            return;
                        }
                    } else {
                        this.sameCentreTicks = 0;
                    }

                    invalidate(client, current, LightFalloff.reach(emission));
                    this.lastCentre = current;
                    this.cooldown = 2;
                    report(emission, centre);
                }
            } else {
                if (this.lastCentre != null) {
                    invalidate(client, this.lastCentre, LightFalloff.reach(14));
                    this.lastCentre = null;
                }
            }
        }
    }

    private static void invalidate(Minecraft client, BlockPos centre, int reach) {
        if (client.level != null) {
            int minX = SectionPos.blockToSectionCoord(centre.getX() - reach);
            int minY = SectionPos.blockToSectionCoord(centre.getY() - reach);
            int minZ = SectionPos.blockToSectionCoord(centre.getZ() - reach);
            int maxX = SectionPos.blockToSectionCoord(centre.getX() + reach);
            int maxY = SectionPos.blockToSectionCoord(centre.getY() + reach);
            int maxZ = SectionPos.blockToSectionCoord(centre.getZ() + reach);
            client.level.setSectionRangeDirty(minX, minY, minZ, maxX, maxY, maxZ);
            int centreX = SectionPos.blockToSectionCoord(centre.getX());
            int centreY = SectionPos.blockToSectionCoord(centre.getY());
            int centreZ = SectionPos.blockToSectionCoord(centre.getZ());
            client.level.setSectionDirtyWithNeighbors(centreX, centreY, centreZ);
            dirtyRanges++;
        }
    }

    private static void report(int emission, Vec3 centre) {
        if (Boolean.getBoolean("moreswitches.debugLight")) {
            long now = System.currentTimeMillis();
            if (now - lastReport >= 3000L) {
                lastReport = now;
                MoreSwitchesMod.LOGGER
                    .info(
                        "[light-move] emission={} centre={},{},{} dirtyRanges={} sampled={} bakedMeshes={}",
                        new Object[]{
                            emission,
                            String.format("%.1f", centre.x),
                            String.format("%.1f", centre.y),
                            String.format("%.1f", centre.z),
                            dirtyRanges,
                            sampledMeshes,
                            bakedMeshes
                        }
                    );
            }
        }
    }
}
