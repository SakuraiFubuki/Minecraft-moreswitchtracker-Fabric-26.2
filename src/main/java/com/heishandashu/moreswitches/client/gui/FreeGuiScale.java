package com.heishandashu.moreswitches.client.gui;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

public final class FreeGuiScale {
    public static final float MIN_SCALE = 0.5F;
    public static final float MAX_SCALE = 8.0F;
    public static final float STEP = 0.05F;
    public static final int MIN_GUI_WIDTH = 320;
    public static final int MIN_GUI_HEIGHT = 180;
    private static volatile float requested;

    private FreeGuiScale() {
    }

    public static boolean active() {
        return requested > 0.0F;
    }

    public static float requested() {
        return requested;
    }

    public static float scale() {
        Window window = window();
        return window == null ? requested : appliedFor(window.getWidth(), window.getHeight());
    }

    public static float appliedFor(int framebufferWidth, int framebufferHeight) {
        return requested <= 0.0F ? 0.0F : Math.min(requested, maxFor(framebufferWidth, framebufferHeight));
    }

    public static float maxUsableScale() {
        Window window = window();
        return window == null ? 8.0F : maxFor(window.getWidth(), window.getHeight());
    }

    public static void setScale(float value) {
        requested = clamp(value);
    }

    public static void disable() {
        requested = 0.0F;
    }

    public static float snap(float value) {
        float stepped = Math.round(value / 0.05F) * 0.05F;
        return clamp(Math.round(stepped * 100.0F) / 100.0F);
    }

    private static float maxFor(int framebufferWidth, int framebufferHeight) {
        float byWidth = framebufferWidth / 320.0F;
        float byHeight = framebufferHeight / 180.0F;
        float limit = Math.min(byWidth, byHeight);
        return Math.max(0.5F, Math.min(8.0F, limit));
    }

    private static float clamp(float value) {
        return value < 0.5F ? 0.5F : Math.min(value, 8.0F);
    }

    private static Window window() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft == null ? null : minecraft.getWindow();
    }
}
