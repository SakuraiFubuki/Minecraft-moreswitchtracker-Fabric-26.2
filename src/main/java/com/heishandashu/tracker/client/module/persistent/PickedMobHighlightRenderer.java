package com.heishandashu.tracker.client.module.persistent;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.client.render.ScreenProjection;
import com.heishandashu.tracker.client.render.TargetIcon;
import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.PickedMobNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.BeforeGizmos;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class PickedMobHighlightRenderer {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("moreswitchtracker", "picked_mob_arrows");
    private static final int MARK_COLOR = -15798;
    private static final int TEXT_COLOR = -6480;
    private static final double SCREEN_FACTOR = 0.035;
    private static final double NEAR_LIMIT = 24.0;
    private static final double ANCHOR_DISTANCE = 12.0;
    private static final double MARGIN = 18.0;
    private static final int ARROW_SIZE = 7;
    private static boolean warned;

    private PickedMobHighlightRenderer() {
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
                                Vec3 eye = self.getEyePosition();
                                Vec3 view = self.getViewVector(1.0F);
                                String dimension = level.dimension().identifier().toString();

                                for (PickedMobHighlightState.Highlight highlight : PickedMobHighlightState.highlights()) {
                                    PickedMobNetworking.PickedMobSnap snap = PickedMobHighlightState.record(highlight.uuid());
                                    if (snap != null && snap.dimension().equals(dimension)) {
                                        Vec3 target = PickedMobHighlightState.position(snap);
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
                                            TargetIcon.draw(drawAt, radius, eye, -15798);
                                            String caption = highlight.name() + "  " + distanceText(distance) + "  " + captionExtra(snap);
                                            Gizmos.billboardText(caption, drawAt.add(0.0, radius * 1.9, 0.0), Style.forColorAndCentered(-6480).withScale(0.9F))
                                                .setAlwaysOnTop();
                                        }
                                    }
                                }
                            } catch (Throwable var17) {
                                if (!warned) {
                                    warned = true;
                                    TrackerMod.LOGGER.warn("[tracker] picked-mob highlight could not draw", var17);
                                }
                            }
                        }
                    }
                }
            );
        HudElementRegistry.addLast(HUD_ID, PickedMobHighlightRenderer::renderArrows);
    }

    private static String captionExtra(PickedMobNetworking.PickedMobSnap snap) {
        return PickedMobHighlightState.itemName(snap).getString() + " x" + snap.count();
    }

    private static String distanceText(double distance) {
        return Component.translatable("tracker.players.distance", new Object[]{String.format("%.0f", distance)}).getString();
    }

    private static void renderArrows(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        if (enabled()) {
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer self = minecraft.player;
            ClientLevel level = minecraft.level;
            if (self != null && level != null && !PickedMobHighlightState.highlights().isEmpty()) {
                int width = minecraft.getWindow().getGuiScaledWidth();
                int height = minecraft.getWindow().getGuiScaledHeight();
                Font font = minecraft.font;
                Vec3 eye = self.getEyePosition();
                Vec3 forward = self.getViewVector(1.0F);
                double fov = ((Integer)minecraft.options.fov().get()).intValue();
                String dimension = level.dimension().identifier().toString();

                for (PickedMobHighlightState.Highlight highlight : PickedMobHighlightState.highlights()) {
                    PickedMobNetworking.PickedMobSnap snap = PickedMobHighlightState.record(highlight.uuid());
                    if (snap != null && snap.dimension().equals(dimension)) {
                        ScreenProjection.Projected projected = ScreenProjection.project(
                            eye, forward, fov, width, height, PickedMobHighlightState.position(snap), 18.0
                        );
                        if (!projected.onScreen()) {
                            drawArrow(graphics, projected.screenX(), projected.screenY(), projected.dirX(), projected.dirY());
                            String label = highlight.name()
                                + "  "
                                + distanceText(projected.distance())
                                + "  "
                                + PickedMobHighlightRenderer.PlayerHighlightRendererTime.format(highlight.remaining());
                            int textWidth = font.width(label);
                            int x = Math.max(2, Math.min(width - textWidth - 2, (int)Math.round(projected.screenX()) - textWidth / 2));
                            int base = (int)Math.round(projected.screenY());
                            int y = Math.max(2, Math.min(height - 10, base + (base > height / 2 ? -14 : 10)));
                            graphics.text(font, Component.literal(label), x, y, -6480);
                        }
                    }
                }
            }
        }
    }

    private static void drawArrow(GuiGraphicsExtractor graphics, double x, double y, double dirX, double dirY) {
        int cx = (int)Math.round(x);
        int cy = (int)Math.round(y);
        if (Math.abs(dirX) >= Math.abs(dirY)) {
            int sign = dirX >= 0.0 ? 1 : -1;

            for (int i = 0; i < 7; i++) {
                int edge = cx - sign * i;
                int half = i + 1;
                graphics.fill(Math.min(edge, edge + sign), cy - half, Math.max(edge, edge + sign), cy + half, -15798);
            }
        } else {
            int sign = dirY >= 0.0 ? -1 : 1;

            for (int i = 0; i < 7; i++) {
                int edge = cy - sign * i;
                int half = i + 1;
                graphics.fill(cx - half, Math.min(edge, edge + sign), cx + half, Math.max(edge, edge + sign), -15798);
            }
        }
    }

    private static boolean enabled() {
        return TrackerModules.isEnabled("persistent_mob_tracking");
    }

    private static final class PlayerHighlightRendererTime {
        static String format(int ticks) {
            int totalSeconds = Math.max(0, ticks) / 20;
            return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
        }
    }
}
