package com.heishandashu.tracker.client.render;

import net.minecraft.world.phys.Vec3;

public final class ScreenProjection {
    private ScreenProjection() {
    }

    public static ScreenProjection.Projected project(Vec3 eye, Vec3 forward, double fovY, int screenWidth, int screenHeight, Vec3 target, double margin) {
        Vec3 f = forward.normalize();
        Vec3 right = new Vec3(-f.z, 0.0, f.x);
        if (right.lengthSqr() < 1.0E-8) {
            right = new Vec3(1.0, 0.0, 0.0);
        }

        right = right.normalize();
        Vec3 up = right.cross(f);
        Vec3 d = target.subtract(eye);
        double xCam = d.dot(right);
        double yCam = d.dot(up);
        double zCam = d.dot(f);
        double distance = d.length();
        double halfFovY = Math.toRadians(fovY) / 2.0;
        double tanY = Math.tan(halfFovY);
        double tanX = tanY * ((double)screenWidth / Math.max(1, screenHeight));
        boolean inFront = zCam > 0.001;
        double nx;
        double ny;
        if (inFront) {
            nx = xCam / zCam / tanX;
            ny = yCam / zCam / tanY;
        } else {
            nx = xCam >= 0.0 ? 1.0 : -1.0;
            double flat = Math.hypot(xCam, yCam);
            ny = flat < 1.0E-6 ? 0.0 : Math.max(-1.0, Math.min(1.0, yCam / flat));
        }

        boolean onScreen = inFront && Math.abs(nx) <= 1.0 && Math.abs(ny) <= 1.0;
        double scale = Math.max(Math.abs(nx), Math.abs(ny));
        if (scale > 1.0) {
            nx /= scale;
            ny /= scale;
        }

        double halfW = screenWidth / 2.0;
        double halfH = screenHeight / 2.0;
        return new ScreenProjection.Projected(
            halfW + nx * Math.max(0.0, halfW - margin), halfH - ny * Math.max(0.0, halfH - margin), nx, ny, distance, onScreen
        );
    }

    public record Projected(double screenX, double screenY, double dirX, double dirY, double distance, boolean onScreen) {
    }
}
