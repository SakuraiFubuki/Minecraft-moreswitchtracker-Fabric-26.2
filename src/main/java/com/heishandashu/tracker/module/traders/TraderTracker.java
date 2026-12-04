package com.heishandashu.tracker.module.traders;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.net.TraderNetworking;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Load;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;

public final class TraderTracker {
    private static final int SYNC_INTERVAL = 20;
    private static final int STALE_TICKS = 72000;
    private static final Map<UUID, TraderTracker.TraderRecord> TRADERS = new LinkedHashMap<>();
    private static int syncTimer;
    private static boolean initialized;

    private TraderTracker() {
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            ServerEntityEvents.ENTITY_LOAD.register((Load)(entity, level) -> onEntityLoaded(entity, level));
            ServerTickEvents.END_SERVER_TICK.register(TraderTracker::serverTick);
        }
    }

    private static void onEntityLoaded(Entity entity, ServerLevel level) {
        if (WanderingTraderTrackingModule.isActive() && entity instanceof WanderingTrader trader) {
            if (!TRADERS.containsKey(trader.getUUID())) {
                TraderTracker.TraderRecord record = new TraderTracker.TraderRecord(trader);
                record.lastSeen = level.getGameTime();
                TRADERS.put(record.uuid, record);
                TrackerMod.LOGGER.info("[tracker] trader: wandering trader appeared at {} {}", record.dimension, trader.blockPosition().toShortString());
                announce(level.getServer(), record);
            }
        }
    }

    private static void serverTick(MinecraftServer server) {
        if (!TRADERS.isEmpty() && WanderingTraderTrackingModule.isActive()) {
            if (++syncTimer >= 20) {
                syncTimer = 0;
                long now = server.overworld() == null ? 0L : server.overworld().getGameTime();
                List<UUID> gone = new ArrayList<>();
                List<TraderNetworking.TraderSnap> snaps = new ArrayList<>(TRADERS.size());

                for (TraderTracker.TraderRecord record : TRADERS.values()) {
                    ServerLevel level = levelOf(server, record.dimension);
                    if (level != null) {
                        if (level.getEntity(record.uuid) instanceof WanderingTrader trader) {
                            record.x = trader.getX();
                            record.y = trader.getY();
                            record.z = trader.getZ();
                            record.despawnTicks = trader.getDespawnDelay();
                            record.lastSeen = level.getGameTime();
                        } else if (now - record.lastSeen > 72000L) {
                            gone.add(record.uuid);
                            continue;
                        }

                        snaps.add(
                            new TraderNetworking.TraderSnap(
                                record.uuid, record.dimension, record.x, record.y, record.z, record.despawnTicks, record.justDetected
                            )
                        );
                    }
                }

                gone.forEach(TRADERS::remove);
                TraderNetworking.TraderListPayload payload = new TraderNetworking.TraderListPayload(snaps);
                boolean delivered = false;

                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    ServerPlayNetworking.send(player, payload);
                    delivered = true;
                }

                if (delivered) {
                    TRADERS.values().forEach(recordx -> recordx.justDetected = false);
                }
            }
        }
    }

    private static void announce(MinecraftServer server, TraderTracker.TraderRecord record) {
        if (server != null) {
            MutableComponent coordinates = Component.literal("[" + (int)record.x + ", " + (int)record.y + ", " + (int)record.z + "]")
                .withStyle(
                    Style.EMPTY
                        .withColor(ChatFormatting.GREEN)
                        .withBold(true)
                        .withClickEvent(new RunCommand("/tracker trader " + record.uuid))
                        .withHoverEvent(new ShowText(Component.translatable("tracker.trader.click_hint")))
                );

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                player.sendSystemMessage(Component.translatable("tracker.trader.spawned", new Object[]{coordinates}));
                player.sendSystemMessage(Component.translatable("tracker.trader.spawned_hint").withStyle(ChatFormatting.GRAY));
            }
        }
    }

    private static ServerLevel levelOf(MinecraftServer server, String dimension) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.dimension().identifier().toString().equals(dimension)) {
                return level;
            }
        }

        return null;
    }

    private static final class TraderRecord {
        final UUID uuid;
        final String dimension;
        double x;
        double y;
        double z;
        int despawnTicks;
        long lastSeen;
        boolean justDetected = true;

        TraderRecord(WanderingTrader trader) {
            this.uuid = trader.getUUID();
            this.dimension = trader.level().dimension().identifier().toString();
            this.x = trader.getX();
            this.y = trader.getY();
            this.z = trader.getZ();
            this.despawnTicks = trader.getDespawnDelay();
        }
    }
}
