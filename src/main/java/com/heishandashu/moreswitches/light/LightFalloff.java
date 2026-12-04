package com.heishandashu.moreswitches.light;

public final class LightFalloff {
    private LightFalloff() {
    }

    public static int levelAt(int emission, double distance) {
        if (emission > 0 && !(distance < 0.0)) {
            int steps = (int)Math.floor(distance);
            int level = emission - steps;
            return Math.max(0, Math.min(15, level));
        } else {
            return 0;
        }
    }

    public static boolean inReach(int emission, double distance) {
        return levelAt(emission, distance) > 0;
    }

    public static int brighterOf(int existing, int simulated) {
        return Math.max(existing, simulated);
    }

    public static int reach(int emission) {
        return Math.max(0, emission - 1);
    }
}
