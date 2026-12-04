package com.heishandashu.tracker.client.module.players;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.client.render.TargetIcon;
import com.heishandashu.tracker.module.TrackerModules;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.BeforeGizmos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

public final class PlayerHighlightRenderer {
    private static final int MARK_COLOR = -33840;
    private static final int TEXT_COLOR = -10510;
    private static final double SCREEN_FACTOR = 0.035;
    private static final double NEAR_LIMIT = 24.0;
    private static final double ANCHOR_DISTANCE = 12.0;
    private static boolean warned;

    private PlayerHighlightRenderer() {
    }

    public static void register() {
        LevelRenderEvents.BEFORE_GIZMOS
            .register(
                (BeforeGizmos)context -> {
                    if (TrackerModules.isEnabled("player_tracking")) {
                        Minecraft minecraft = Minecraft.getInstance();
                        ClientLevel level = minecraft.level;
                        LocalPlayer self = minecraft.player;
                        if (level != null && self != null && !PlayerHighlightState.active().isEmpty()) {
                            try {
                                Vec3 eye = self.getEyePosition();
                                Vec3 view = self.getViewVector(1.0F);
                                String dimension = level.dimension().identifier().toString();

                                for (PlayerHighlightState.Entry entry : PlayerHighlightState.active()) {
                                    Vec3 target = PlayerPositions.resolve(level, dimension, entry.uuid());
                                    if (target != null) {
                                        double distance = eye.distanceTo(target);
                                        if (!(distance < 0.05)) {
                                            Vec3 drawAt;
                                            if (distance <= 24.0) {
                                                drawAt = target;
                                            } else {
                                                Vec3 direction = target.subtract(eye).scale(1.0 / distance);
                                                if (direction.dot(view) <= 0.05) {
                                                    continue;
                                                }

                                                drawAt = eye.add(direction.scale(12.0));
                                            }

                                            double radius = TargetIcon.screenConstantRadius(drawAt, eye, 0.035);
                                            TargetIcon.draw(drawAt, radius, eye, -33840);
                                            String caption = entry.name()
                                                + "  "
                                                + Component.translatable("tracker.players.distance", new Object[]{String.format("%.0f", distance)}).getString()
                                                + "  "
                                                + formatTime(entry.remaining());
                                            Gizmos.billboardText(caption, drawAt.add(0.0, radius * 1.9, 0.0), Style.forColorAndCentered(-10510).withScale(0.9F))
                                                .setAlwaysOnTop();
                                        }
                                    }
                                }
                            } catch (Throwable var16) {
                                if (!warned) {
                                    warned = true;
                                    TrackerMod.LOGGER.warn("[tracker] player highlight could not draw; disabling it for this session", var16);
                                }
                            }
                        }
                    }
                }
            );
    }

    static String formatTime(int ticks) {
        int totalSeconds = Math.max(0, ticks) / 20;
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }
}
