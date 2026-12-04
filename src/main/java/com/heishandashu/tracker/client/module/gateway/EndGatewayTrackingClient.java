package com.heishandashu.tracker.client.module.gateway;

import com.heishandashu.tracker.client.module.ClientTrackerModule;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;

public final class EndGatewayTrackingClient implements ClientTrackerModule {
    private static EndGatewayTrackingClient.Marked marked;
    private static int clientTicks;
    private boolean registered;

    @Override
    public String id() {
        return "end_gateway_tracking";
    }

    @Override
    public void registerClient() {
        if (!this.registered) {
            this.registered = true;
            EndGatewayOverlay.register();
            ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> clientTicks++);
        }
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (!enabled) {
            marked = null;
        } else {
            search(Minecraft.getInstance());
        }
    }

    public static int search(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        LocalPlayer self = minecraft.player;
        if (level != null && self != null) {
            if (!level.dimension().equals(Level.END)) {
                feedback(minecraft, Component.translatable("tracker.gateway.wrong_dimension").withStyle(ChatFormatting.RED));
                return 0;
            } else {
                BlockPos found = nearestGateway(level, self.blockPosition());
                if (found == null) {
                    feedback(minecraft, Component.translatable("tracker.gateway.none", new Object[]{Integer.toString(256)}));
                    return 0;
                } else {
                    marked = new EndGatewayTrackingClient.Marked(
                        level.dimension().identifier().toString(), found.getX() + 0.5, found.getY() + 0.5, found.getZ() + 0.5, clientTicks + 12000
                    );
                    feedback(
                        minecraft,
                        Component.translatable(
                            "tracker.gateway.found",
                            new Object[]{
                                Component.literal("[" + found.getX() + ", " + found.getY() + ", " + found.getZ() + "]").withStyle(ChatFormatting.LIGHT_PURPLE)
                            }
                        )
                    );
                    return 1;
                }
            }
        } else {
            return 0;
        }
    }

    private static BlockPos nearestGateway(ClientLevel level, BlockPos around) {
        int centreChunkX = around.getX() >> 4;
        int centreChunkZ = around.getZ() >> 4;
        int radius = 16;
        List<BlockPos> matches = new ArrayList<>();

        for (int cx = centreChunkX - radius; cx <= centreChunkX + radius; cx++) {
            for (int cz = centreChunkZ - radius; cz <= centreChunkZ + radius; cz++) {
                ChunkAccess chunk = level.getChunk(cx, cz, ChunkStatus.FULL, false);
                if (chunk != null) {
                    chunk.findBlocks(state -> state.is(Blocks.END_GATEWAY), (posx, state) -> matches.add(posx.immutable()));
                }
            }
        }

        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;

        for (BlockPos pos : matches) {
            double distance = pos.distSqr(around);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos;
            }
        }

        return best;
    }

    static EndGatewayTrackingClient.Marked marked(int now) {
        return marked != null && now < marked.untilTick() ? marked : null;
    }

    static int now() {
        return clientTicks;
    }

    static Vec3 position(EndGatewayTrackingClient.Marked mark) {
        return new Vec3(mark.x(), mark.y(), mark.z());
    }

    private static void feedback(Minecraft minecraft, Component message) {
        minecraft.gui.hud.getChat().addClientSystemMessage(message);
    }

    record Marked(String dimension, double x, double y, double z, int untilTick) {
        int remaining(int now) {
            return Math.max(0, this.untilTick - now);
        }
    }
}
