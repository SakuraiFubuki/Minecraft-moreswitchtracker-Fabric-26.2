package com.heishandashu.tracker.client.render;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class CameraProjection {
    private CameraProjection() {
    }

    public static boolean project(Minecraft minecraft, Vec3 point, int width, int height, float[] out) {
        Camera camera = minecraft.gameRenderer.mainCamera();
        Vec3 eye = camera.position();
        Matrix4f viewProjection = camera.getViewRotationProjectionMatrix(new Matrix4f());
        Vector4f clip = viewProjection.transform(new Vector4f((float)(point.x - eye.x), (float)(point.y - eye.y), (float)(point.z - eye.z), 1.0F));
        if (clip.w <= 1.0E-4F) {
            return false;
        } else {
            float ndcX = clip.x / clip.w;
            float ndcY = clip.y / clip.w;
            if (!(Math.abs(ndcX) > 1.0F) && !(Math.abs(ndcY) > 1.0F)) {
                out[0] = (ndcX * 0.5F + 0.5F) * width;
                out[1] = (0.5F - ndcY * 0.5F) * height;
                return true;
            } else {
                return false;
            }
        }
    }

    public static Vec3 eye(Minecraft minecraft) {
        return minecraft.gameRenderer.mainCamera().position();
    }
}
