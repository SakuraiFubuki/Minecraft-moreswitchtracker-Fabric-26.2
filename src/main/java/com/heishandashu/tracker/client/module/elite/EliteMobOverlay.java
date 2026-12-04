package com.heishandashu.tracker.client.module.elite;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.client.render.EdgeArrow;
import com.heishandashu.tracker.client.render.ScreenProjection;
import com.heishandashu.tracker.client.render.TargetIcon;
import com.heishandashu.tracker.module.TrackerModules;
import java.util.List;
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

public final class EliteMobOverlay {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("moreswitchtracker", "elite_arrows");
    private static final int MARK_COLOR = -38054;
    private static final int TEXT_COLOR = -9774;
    private static final int HEALTH_COLOR = -19290;
    private static final double SCREEN_FACTOR = 0.035;
    private static final double NEAR_LIMIT = 24.0;
    private static final double ANCHOR_DISTANCE = 12.0;
    private static final double ARROW_MARGIN = 18.0;
    private static boolean warned;

    private EliteMobOverlay() {
    }

    public static void register() {
        LevelRenderEvents.BEFORE_GIZMOS
            .register(
                (BeforeGizmos)context -> {
                    if (enabled()) {
                        Minecraft minecraft = Minecraft.getInstance();
                        ClientLevel level = minecraft.level;
                        LocalPlayer self = minecraft.player;
                        if (level != null && self != null) {
                            try {
                                String dimension = level.dimension().identifier().toString();
                                Vec3 eye = self.getEyePosition();
                                Vec3 view = self.getViewVector(1.0F);

                                for (EliteMobTrackingClient.Highlight elite : EliteMobTrackingClient.highlights()) {
                                    if (elite.dimension().equals(dimension)) {
                                        Vec3 target = new Vec3(elite.x(), elite.y(), elite.z());
                                        double distance = eye.distanceTo(target);
                                        if (!(distance < 0.05)) {
                                            Vec3 drawAt;
                                            double lineOffset;
                                            if (distance <= 24.0) {
                                                drawAt = target.add(0.0, 2.4, 0.0);
                                                lineOffset = 0.4;
                                            } else {
                                                Vec3 direction = target.subtract(eye).scale(1.0 / distance);
                                                if (direction.dot(view) <= 0.05) {
                                                    continue;
                                                }

                                                drawAt = eye.add(direction.scale(12.0));
                                                lineOffset = TargetIcon.screenConstantRadius(drawAt, eye, 0.035) * 1.9;
                                            }

                                            if (distance <= 24.0) {
                                                double radius = TargetIcon.screenConstantRadius(drawAt, eye, 0.035);
                                                TargetIcon.draw(drawAt, radius, eye, -38054);
                                                lineOffset = radius * 1.9;
                                            }

                                            if (distance <= 30.0) {
                                                String health = Component.translatable(
                                                        "tracker.elite.health",
                                                        new Object[]{String.format("%.0f", elite.health()), String.format("%.0f", elite.maxHealth())}
                                                    )
                                                    .getString();
                                                Gizmos.billboardText(
                                                        health, drawAt.add(0.0, lineOffset, 0.0), Style.forColorAndCentered(-19290).withScale(0.8F)
                                                    )
                                                    .setAlwaysOnTop();
                                                lineOffset += 0.55;
                                            }

                                            String caption = elite.name()
                                                + "  "
                                                + distanceText(distance)
                                                + "  "
                                                + EliteMobTrackingClient.clock(elite.remaining());
                                            Gizmos.billboardText(caption, drawAt.add(0.0, lineOffset, 0.0), Style.forColorAndCentered(-9774).withScale(0.85F))
                                                .setAlwaysOnTop();
                                        }
                                    }
                                }
                            } catch (Throwable var17) {
                                if (!warned) {
                                    warned = true;
                                    TrackerMod.LOGGER.warn("[tracker] elite overlay could not draw", var17);
                                }
                            }
                        }
                    }
                }
            );
        HudElementRegistry.addLast(HUD_ID, EliteMobOverlay::renderArrows);
    }

    private static String distanceText(double distance) {
        return Component.translatable("tracker.players.distance", new Object[]{String.format("%.0f", distance)}).getString();
    }

    private static void renderArrows(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        if (enabled()) {
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer self = minecraft.player;
            ClientLevel level = minecraft.level;
            if (self != null && level != null) {
                List<EliteMobTrackingClient.Highlight> highlights = EliteMobTrackingClient.highlights();
                if (!highlights.isEmpty()) {
                    int width = minecraft.getWindow().getGuiScaledWidth();
                    int height = minecraft.getWindow().getGuiScaledHeight();
                    Vec3 eye = self.getEyePosition();
                    Vec3 forward = self.getViewVector(1.0F);
                    double fov = ((Integer)minecraft.options.fov().get()).intValue();
                    String dimension = level.dimension().identifier().toString();

                    for (EliteMobTrackingClient.Highlight elite : highlights) {
                        if (elite.dimension().equals(dimension)) {
                            ScreenProjection.Projected projected = ScreenProjection.project(
                                eye, forward, fov, width, height, new Vec3(elite.x(), elite.y(), elite.z()), 18.0
                            );
                            if (!projected.onScreen()) {
                                String label = elite.name() + "  " + distanceText(projected.distance());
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
                                    -38054
                                );
                            }
                        }
                    }
                }
            }
        }
    }

    private static boolean enabled() {
        return TrackerModules.isEnabled("elite_mob_tracking");
    }
}
