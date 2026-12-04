package com.heishandashu.tracker.client.module.legacy;

import com.heishandashu.tracker.TrackerMod;
import com.heishandashu.tracker.client.render.TargetIcon;
import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.DtpNetworking;
import java.util.UUID;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.BeforeGizmos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo.Style;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

public final class LegacyGizmoRenderer {
    private static final int ICON_COLOR = -4953601;
    private static final int ITEM_STROKE = -4953601;
    private static final int TEXT_COLOR = -1849089;
    private static final double ICON_SCREEN_FACTOR = 0.035;
    private static boolean warned;

    private LegacyGizmoRenderer() {
    }

    public static void register() {
        LevelRenderEvents.BEFORE_GIZMOS.register((BeforeGizmos)context -> {
            if (TrackerModules.isEnabled("legacy_tracking")) {
                DtpNetworking.DeathSnap snap = LegacyHighlightState.active();
                if (snap != null && LegacyHighlightState.isCurrentDimension(snap)) {
                    Minecraft minecraft = Minecraft.getInstance();
                    ClientLevel level = minecraft.level;
                    if (level != null) {
                        try {
                            draw(level, snap);
                        } catch (Throwable var5) {
                            if (!warned) {
                                warned = true;
                                TrackerMod.LOGGER.warn("[tracker] legacy highlight could not draw; disabling it for this session", var5);
                            }
                        }
                    }
                }
            }
        });
    }

    private static void draw(ClientLevel level, DtpNetworking.DeathSnap snap) {
        Vec3 centre = new Vec3(snap.x() + 0.5, snap.y() + 0.5, snap.z() + 0.5);
        LocalPlayer player = Minecraft.getInstance().player;
        Vec3 eye = player == null ? centre.add(0.0, 0.0, 8.0) : player.getEyePosition();
        double radius = TargetIcon.screenConstantRadius(centre, eye, 0.035);
        TargetIcon.draw(centre, radius, eye, -4953601);
        String caption = snap.remainingTicks() > 0 ? snap.id() + "  " + formatTime(snap.remainingTicks()) : snap.id();
        Gizmos.billboardText(caption, centre.add(0.0, radius * 1.9, 0.0), Style.forColorAndCentered(-1849089).withScale(0.9F)).setAlwaysOnTop();

        for (UUID uuid : snap.itemIds()) {
            if (level.getEntity(uuid) instanceof ItemEntity item) {
                Gizmos.cuboid(item.getBoundingBox().inflate(0.12), GizmoStyle.stroke(-4953601, 2.0F)).setAlwaysOnTop();
                String label = item.getItem().getHoverName().getString() + " x" + item.getItem().getCount() + "  " + formatTime(snap.remainingTicks());
                Gizmos.billboardText(label, item.position().add(0.0, 0.9, 0.0), Style.forColorAndCentered(-1849089).withScale(0.85F)).setAlwaysOnTop();
            }
        }
    }

    public static String formatTime(int ticks) {
        int totalSeconds = Math.max(0, ticks) / 20;
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }
}
