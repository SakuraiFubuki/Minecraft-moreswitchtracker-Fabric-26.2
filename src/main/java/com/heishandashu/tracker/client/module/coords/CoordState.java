package com.heishandashu.tracker.client.module.coords;

import com.heishandashu.tracker.config.TrackerConfig;
import net.minecraft.resources.Identifier;

public final class CoordState {
    private CoordState() {
    }

    public static CoordState.Point point() {
        String raw = TrackerConfig.get().getValue("custom_coord_tracking.point", "");
        return decode(raw);
    }

    public static CoordState.Point store(String dimension, double x, double y, double z) {
        CoordState.Point point = new CoordState.Point(dimension, x, y, z);
        TrackerConfig.get().setValue("custom_coord_tracking.point", point.encode());
        return point;
    }

    public static boolean forget() {
        return TrackerConfig.get().removeValue("custom_coord_tracking.point");
    }

    static CoordState.Point decode(String raw) {
        if (raw != null && !raw.isEmpty()) {
            String[] parts = raw.split("\\|");
            if (parts.length != 4) {
                return null;
            } else {
                try {
                    Identifier dimension = Identifier.tryParse(parts[0]);
                    return dimension == null
                        ? null
                        : new CoordState.Point(dimension.toString(), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
                } catch (NumberFormatException var3) {
                    return null;
                }
            }
        } else {
            return null;
        }
    }

    private static String round(double value) {
        return value == Math.rint(value) ? Long.toString((long)value) : String.format("%.2f", value);
    }

    private static String loose(double value) {
        return round(value);
    }

    public static CoordState.Point parseTyped(String text, String dimension) {
        if (text != null && dimension != null) {
            String cleaned = text.trim().replace(",", " ").replaceAll("\\s+", " ");
            if (cleaned.isEmpty()) {
                return null;
            } else {
                String[] parts = cleaned.split(" ");
                if (parts.length != 3) {
                    return null;
                } else {
                    try {
                        return new CoordState.Point(dimension, Double.parseDouble(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
                    } catch (NumberFormatException var5) {
                        return null;
                    }
                }
            }
        } else {
            return null;
        }
    }

    public record Point(String dimension, double x, double y, double z) {
        public String pretty() {
            return "[" + CoordState.round(this.x) + ", " + CoordState.round(this.y) + ", " + CoordState.round(this.z) + "]";
        }

        public String editable() {
            return CoordState.loose(this.x) + " " + CoordState.loose(this.y) + " " + CoordState.loose(this.z);
        }

        String encode() {
            return this.dimension + "|" + this.x + "|" + this.y + "|" + this.z;
        }
    }
}
