package com.heishandashu.tracker.client.module.lag;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.client.render.EdgeArrow;
import com.heishandashu.tracker.client.render.ScreenProjection;
import com.heishandashu.tracker.client.render.TargetIcon;
import com.heishandashu.tracker.module.TrackerModules;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.BeforeGizmos;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class LagOverlay {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("moreswitchtracker", "lag_arrows");
    private static final int MARK_COLOR = -9447169;
    private static final int TEXT_COLOR = -3280897;
    private static final double SCREEN_FACTOR = 0.035;
    private static final double NEAR_LIMIT = 24.0;
    private static final double ANCHOR_DISTANCE = 12.0;
    private static final double ARROW_MARGIN = 18.0;
    private static boolean warned;

    private LagOverlay() {
    }

    public static void register() {
        LevelRenderEvents.BEFORE_GIZMOS
            .register(
                (BeforeGizmos)context -> {
                    if (enabled()) {
                        Minecraft minecraft = Minecraft.getInstance();
                        ClientLevel level = minecraft.level;
                        LocalPlayer self = minecraft.player;
                        if (level != null && self != null && !LagState.highlights().isEmpty()) {
                            try {
                                Vec3 eye = self.getEyePosition();
                                Vec3 view = self.getViewVector(1.0F);
                                String dimension = level.dimension().identifier().toString();

                                for (LagState.Spot spot : LagState.highlights()) {
                                    if (spot.dimension().equals(dimension)) {
                                        Vec3 target = new Vec3(spot.x(), spot.y(), spot.z());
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
                                            TargetIcon.draw(drawAt, radius, eye, -9447169);
                                            String caption = LagState.label(spot.id())
                                                + "  "
                                                + spot.name()
                                                + "  "
                                                + distanceText(distance)
                                                + "  "
                                                + LagState.clock(spot.remaining());
                                            Gizmos.billboardText(
                                                    caption, drawAt.add(0.0, radius * 1.9, 0.0), Style.forColorAndCentered(-3280897).withScale(0.85F)
                                                )
                                                .setAlwaysOnTop();
                                        }
                                    }
                                }
                            } catch (Throwable var16) {
                                if (!warned) {
                                    warned = true;
                                    TrackerMod.LOGGER.warn("[tracker] lag overlay could not draw", var16);
                                }
                            }
                        }
                    }
                }
            );
        HudElementRegistry.addLast(HUD_ID, LagOverlay::renderArrows);
    }

    private static String distanceText(double distance) {
        return Component.translatable("tracker.players.distance", new Object[]{String.format("%.0f", distance)}).getString();
    }

    private static void renderArrows(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        if (enabled()) {
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer self = minecraft.player;
            ClientLevel level = minecraft.level;
            if (self != null && level != null && !LagState.highlights().isEmpty()) {
                int width = minecraft.getWindow().getGuiScaledWidth();
                int height = minecraft.getWindow().getGuiScaledHeight();
                Vec3 eye = self.getEyePosition();
                Vec3 forward = self.getViewVector(1.0F);
                double fov = ((Integer)minecraft.options.fov().get()).intValue();
                String dimension = level.dimension().identifier().toString();

                for (LagState.Spot spot : LagState.highlights()) {
                    if (spot.dimension().equals(dimension)) {
                        ScreenProjection.Projected projected = ScreenProjection.project(
                            eye, forward, fov, width, height, new Vec3(spot.x(), spot.y(), spot.z()), 18.0
                        );
                        if (!projected.onScreen()) {
                            String label = LagState.label(spot.id()) + "  " + distanceText(projected.distance());
                            EdgeArrow.draw(
                                graphics,
                                minecraft.font,
                                width,
                                height,
                                projected.screenX(),
                                projected.screenY(),
                                projected.dirX(),
                                projected.dirY(),
                                label,
                                -9447169
                            );
                        }
                    }
                }
            }
        }
    }

    private static boolean enabled() {
        return TrackerModules.isEnabled("lag_source_tracking");
    }
}
