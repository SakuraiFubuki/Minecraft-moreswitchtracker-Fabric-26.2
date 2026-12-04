package com.heishandashu.tracker.client.module.gateway;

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

public final class EndGatewayOverlay {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("moreswitchtracker", "gateway_arrows");
    private static final int MARK_COLOR = -3568641;
    private static final int TEXT_COLOR = -1452289;
    private static final double SCREEN_FACTOR = 0.04;
    private static final double NEAR_LIMIT = 24.0;
    private static final double ANCHOR_DISTANCE = 12.0;
    private static final double ARROW_MARGIN = 18.0;
    private static boolean warned;

    private EndGatewayOverlay() {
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
                            EndGatewayTrackingClient.Marked mark = EndGatewayTrackingClient.marked(EndGatewayTrackingClient.now());
                            if (mark != null && mark.dimension().equals(level.dimension().identifier().toString())) {
                                try {
                                    Vec3 target = EndGatewayTrackingClient.position(mark);
                                    Vec3 eye = self.getEyePosition();
                                    Vec3 view = self.getViewVector(1.0F);
                                    double distance = eye.distanceTo(target);
                                    if (distance < 0.05) {
                                        return;
                                    }

                                    Vec3 drawAt;
                                    double lineOffset;
                                    if (distance <= 24.0) {
                                        drawAt = target;
                                        lineOffset = 1.2;
                                    } else {
                                        Vec3 direction = target.subtract(eye).scale(1.0 / distance);
                                        if (direction.dot(view) <= 0.05) {
                                            return;
                                        }

                                        drawAt = eye.add(direction.scale(12.0));
                                        lineOffset = TargetIcon.screenConstantRadius(drawAt, eye, 0.04) * 1.9;
                                    }

                                    double radius = TargetIcon.screenConstantRadius(drawAt, eye, 0.04);
                                    TargetIcon.draw(drawAt, radius, eye, -3568641);
                                    String caption = Component.translatable("tracker.gateway.label").getString()
                                        + "  "
                                        + Component.translatable("tracker.players.distance", new Object[]{String.format("%.0f", distance)}).getString()
                                        + "  "
                                        + clock(mark.remaining(EndGatewayTrackingClient.now()));
                                    Gizmos.billboardText(caption, drawAt.add(0.0, lineOffset, 0.0), Style.forColorAndCentered(-1452289).withScale(0.85F))
                                        .setAlwaysOnTop();
                                } catch (Throwable var16) {
                                    if (!warned) {
                                        warned = true;
                                        TrackerMod.LOGGER.warn("[tracker] gateway overlay could not draw", var16);
                                    }
                                }
                            }
                        }
                    }
                }
            );
        HudElementRegistry.addLast(HUD_ID, EndGatewayOverlay::renderArrow);
    }

    private static void renderArrow(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        if (enabled()) {
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer self = minecraft.player;
            ClientLevel level = minecraft.level;
            if (self != null && level != null) {
                EndGatewayTrackingClient.Marked mark = EndGatewayTrackingClient.marked(EndGatewayTrackingClient.now());
                if (mark != null && mark.dimension().equals(level.dimension().identifier().toString())) {
                    int width = minecraft.getWindow().getGuiScaledWidth();
                    int height = minecraft.getWindow().getGuiScaledHeight();
                    ScreenProjection.Projected projected = ScreenProjection.project(
                        self.getEyePosition(),
                        self.getViewVector(1.0F),
                        ((Integer)minecraft.options.fov().get()).intValue(),
                        width,
                        height,
                        EndGatewayTrackingClient.position(mark),
                        18.0
                    );
                    if (!projected.onScreen()) {
                        String label = Component.translatable("tracker.gateway.label").getString()
                            + "  "
                            + Component.translatable("tracker.players.distance", new Object[]{String.format("%.0f", projected.distance())}).getString();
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
                            -3568641
                        );
                    }
                }
            }
        }
    }

    private static String clock(int ticks) {
        int totalSeconds = Math.max(0, ticks) / 20;
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    private static boolean enabled() {
        return TrackerModules.isEnabled("end_gateway_tracking");
    }
}
