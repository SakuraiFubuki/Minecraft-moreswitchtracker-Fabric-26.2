package com.heishandashu.tracker.client.module.coords;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.client.render.CameraProjection;
import com.heishandashu.tracker.client.render.EdgeArrow;
import com.heishandashu.tracker.client.render.HudMarker;
import com.heishandashu.tracker.client.render.ScreenProjection;
import com.heishandashu.tracker.module.coords.CustomCoordTrackingModule;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.BeforeGizmos;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class CoordOverlay {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("moreswitchtracker", "custom_coord_arrow");
    private static final int MARK_COLOR = -11545857;
    private static final int TEXT_COLOR = -3280897;
    private static final double SCREEN_FACTOR = 0.035;
    private static final double ARROW_MARGIN = 18.0;
    private static final double BOX_HALF = 0.6;
    private static final int LABEL_GAP = 5;
    private static final int MARK_RADIUS = 7;
    private static boolean warned;

    private CoordOverlay() {
    }

    public static void register() {
        LevelRenderEvents.BEFORE_GIZMOS.register((BeforeGizmos)context -> {
            if (active()) {
                try {
                    drawWorld();
                } catch (Throwable var2) {
                    if (!warned) {
                        warned = true;
                        TrackerMod.LOGGER.warn("[tracker] custom coordinate could not draw", var2);
                    }
                }
            }
        });
        HudElementRegistry.addLast(HUD_ID, CoordOverlay::renderArrow);
    }

    private static CoordState.Point visiblePoint(ClientLevel level) {
        if (active() && level != null) {
            CoordState.Point point = CoordState.point();
            return point != null && point.dimension().equals(level.dimension().identifier().toString()) ? point : null;
        } else {
            return null;
        }
    }

    private static void drawWorld() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer self = minecraft.player;
        CoordState.Point point = visiblePoint(level);
        if (point != null && self != null) {
            Vec3 eye = self.getEyePosition();
            Vec3 target = new Vec3(point.x(), point.y(), point.z());
            double distance = eye.distanceTo(target);
            AABB box = new AABB(target.x - 0.6, target.y - 0.6, target.z - 0.6, target.x + 0.6, target.y + 0.6, target.z + 0.6);
            Gizmos.cuboid(box, GizmoStyle.stroke(-11545857, 2.0F)).setAlwaysOnTop();
        }
    }

    private static void renderArrow(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer self = minecraft.player;
        CoordState.Point point = visiblePoint(level);
        if (point != null && self != null) {
            Vec3 eye = CameraProjection.eye(minecraft);
            Vec3 target = new Vec3(point.x(), point.y(), point.z());
            double distance = eye.distanceTo(target);
            int width = minecraft.getWindow().getGuiScaledWidth();
            int height = minecraft.getWindow().getGuiScaledHeight();
            String caption = point.pretty() + "  " + distanceText(distance);
            float[] screen = new float[2];
            if (CameraProjection.project(minecraft, target, width, height, screen)) {
                int centerX = Math.round(screen[0]);
                int centerY = Math.round(screen[1]);
                HudMarker.mark(graphics, centerX, centerY, 7, -11545857);
                HudMarker.centeredText(graphics, minecraft.font, caption, centerX, centerY - 7 - 5 - 9, width, height, -3280897);
            } else {
                ScreenProjection.Projected projected = ScreenProjection.project(
                    eye, self.getViewVector(1.0F), ((Integer)minecraft.options.fov().get()).intValue(), width, height, target, 18.0
                );
                EdgeArrow.draw(
                    graphics, minecraft.font, width, height, projected.screenX(), projected.screenY(), projected.dirX(), projected.dirY(), caption, -11545857
                );
            }
        }
    }

    private static int clamp(int value, int min, int max) {
        return value < min ? min : Math.min(value, max);
    }

    private static String distanceText(double distance) {
        return Component.translatable("tracker.players.distance", new Object[]{String.format("%.0f", distance)}).getString();
    }

    private static boolean active() {
        return CustomCoordTrackingModule.isActive();
    }
}
