package com.heishandashu.tracker.client.module.legacy;

import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.DtpNetworking;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class LegacyHud {
    private static final int X = 6;
    private static final int TOP = 6;
    private static final int LINE_HEIGHT = 11;
    private static final int LABEL_COLOR = -6553701;

    private LegacyHud() {
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        if (TrackerModules.isEnabled("legacy_tracking") && LegacyHighlightState.hasAnything()) {
            Minecraft minecraft = Minecraft.getInstance();
            Font font = minecraft.font;
            int y = 6;
            DtpNetworking.DeathSnap active = LegacyHighlightState.active();

            for (DtpNetworking.DeathSnap snap : LegacyHighlightState.all()) {
                if (LegacyHighlightState.isCurrentDimension(snap)) {
                    boolean isActive = active != null && active.id().equals(snap.id());
                    boolean hasItems = !snap.itemIds().isEmpty();
                    if (isActive || hasItems || snap.remainingTicks() > 0) {
                        String label = (isActive ? "▶ " : "  ") + snap.id();
                        if (snap.remainingTicks() > 0) {
                            label = label + "  " + LegacyGizmoRenderer.formatTime(snap.remainingTicks());
                        }

                        if (hasItems) {
                            label = label + "  (" + snap.itemIds().size() + ")";
                        }

                        Component line = Component.literal(label);
                        graphics.text(font, line, 6, y, isActive ? -1 : -6553701);
                        y += 11;
                    }
                }
            }
        }
    }
}
