package com.heishandashu.tracker.client.module.coords;

import com.heishandashu.tracker.client.module.ClientTrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;

public final class CustomCoordTrackingClient implements ClientTrackerModule {
    private boolean registered;

    @Override
    public String id() {
        return "custom_coord_tracking";
    }

    @Override
    public void registerClient() {
        if (!this.registered) {
            this.registered = true;
            CoordOverlay.register();
        }
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (enabled && CoordState.point() == null) {
            feedback(Component.translatable("tracker.coord.no_point").withStyle(ChatFormatting.YELLOW));
        }
    }

    public static int set(String rawX, String rawY, String rawZ) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (minecraft.player != null && level != null) {
            double baseX = minecraft.player.getX();
            double baseY = minecraft.player.getY();
            double baseZ = minecraft.player.getZ();
            Double x = axis(rawX, baseX);
            Double y = axis(rawY, baseY);
            Double z = axis(rawZ, baseZ);
            if (x != null && y != null && z != null) {
                CoordState.Point point = CoordState.store(level.dimension().identifier().toString(), x, y, z);
                TrackerModules.setEnabled("custom_coord_tracking", true);
                feedback(Component.translatable("tracker.coord.set", new Object[]{Component.literal(point.pretty()).withStyle(ChatFormatting.AQUA)}));
                return 1;
            } else {
                feedback(Component.translatable("tracker.coord.bad_number").withStyle(ChatFormatting.RED));
                return 0;
            }
        } else {
            feedback(Component.translatable("tracker.coord.no_world").withStyle(ChatFormatting.RED));
            return 0;
        }
    }

    public static int show() {
        CoordState.Point point = CoordState.point();
        if (point == null) {
            feedback(Component.translatable("tracker.coord.no_point").withStyle(ChatFormatting.YELLOW));
            return 0;
        } else {
            TrackerModules.setEnabled("custom_coord_tracking", true);
            feedback(Component.translatable("tracker.coord.resumed", new Object[]{Component.literal(point.pretty()).withStyle(ChatFormatting.AQUA)}));
            return 1;
        }
    }

    public static int hide() {
        TrackerModules.setEnabled("custom_coord_tracking", false);
        feedback(Component.translatable("tracker.coord.off"));
        return 1;
    }

    public static int clear() {
        boolean had = CoordState.forget();
        TrackerModules.setEnabled("custom_coord_tracking", false);
        feedback(Component.translatable(had ? "tracker.coord.cleared" : "tracker.coord.no_point"));
        return had ? 1 : 0;
    }

    private static Double axis(String raw, double base) {
        String text = raw.trim();

        try {
            if (text.equals("~")) {
                return base;
            } else {
                return text.startsWith("~") ? base + Double.parseDouble(text.substring(1)) : Double.parseDouble(text);
            }
        } catch (NumberFormatException var5) {
            return null;
        }
    }

    private static void feedback(Component message) {
        Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(message);
    }
}
