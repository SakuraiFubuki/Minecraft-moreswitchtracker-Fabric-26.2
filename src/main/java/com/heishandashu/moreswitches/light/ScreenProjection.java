package com.heishandashu.moreswitches.light;

public final class ScreenProjection {
    public static final ScreenProjection.Point MISS = new ScreenProjection.Point(Double.NaN, Double.NaN);

    private ScreenProjection() {
    }

    public static ScreenProjection.Point project(
        double eyeX,
        double eyeY,
        double eyeZ,
        double lookX,
        double lookY,
        double lookZ,
        double worldX,
        double worldY,
        double worldZ,
        double fovDegrees,
        int width,
        int height
    ) {
        double length = Math.sqrt(lookX * lookX + lookY * lookY + lookZ * lookZ);
        if (length < 1.0E-9) {
            return MISS;
        } else {
            double fx = lookX / length;
            double fy = lookY / length;
            double fz = lookZ / length;
            double rx = worldX - eyeX;
            double ry = worldY - eyeY;
            double rz = worldZ - eyeZ;
            double depth = rx * fx + ry * fy + rz * fz;
            if (depth <= 1.0E-4) {
                return MISS;
            } else {
                double sx = fy * 0.0 - fz * 1.0;
                double sy = fz * 0.0 - fx * 0.0;
                double sz = fx * 1.0 - fy * 0.0;
                double slen = Math.sqrt(sx * sx + sy * sy + sz * sz);
                if (slen < 1.0E-8) {
                    sx = fz * 0.0 - fy * 1.0;
                    sy = fx * 1.0 - fz * 0.0;
                    sz = fy * 0.0 - fx * 0.0;
                    slen = Math.sqrt(sx * sx + sy * sy + sz * sz);
                    if (slen < 1.0E-8) {
                        return MISS;
                    }
                }

                sx /= slen;
                sy /= slen;
                sz /= slen;
                double ux = sy * fz - sz * fy;
                double uy = sz * fx - sx * fz;
                double uz = sx * fy - sy * fx;
                double halfHeight = Math.tan(Math.toRadians(fovDegrees) / 2.0);
                double aspect = (double)width / height;
                double ndcX = (rx * sx + ry * sy + rz * sz) / depth / (halfHeight * aspect);
                double ndcY = (rx * ux + ry * uy + rz * uz) / depth / halfHeight;
                double x = (ndcX * 0.5 + 0.5) * width;
                double y = (0.5 - ndcY * 0.5) * height;
                return new ScreenProjection.Point(x, y);
            }
        }
    }

    public static boolean onScreen(ScreenProjection.Point point, int width, int height, int margin) {
        return point != null && !Double.isNaN(point.x()) && !Double.isNaN(point.y())
            ? point.x() >= -margin && point.x() <= width + margin && point.y() >= -margin && point.y() <= height + margin
            : false;
    }

    public record Point(double x, double y) {
    }
}
