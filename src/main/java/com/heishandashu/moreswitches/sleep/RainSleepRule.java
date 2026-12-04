package com.heishandashu.moreswitches.sleep;

import com.heishandashu.moreswitches.config.ModSettings;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;

public final class RainSleepRule {
    private RainSleepRule() {
    }

    public static boolean allowsSleep(Level level) {
        return allowsSleep(isActive(), level.isRaining(), hasWeather(level));
    }

    public static boolean hasWeather(Level level) {
        return level.dimensionType().hasSkyLight() ? !level.getBiome(level.getRespawnData().pos()).is(BiomeTags.IS_NETHER) : false;
    }

    public static boolean allowsSleep(boolean switchOn, boolean raining, boolean weatherDimension) {
        return switchOn && weatherDimension && raining;
    }

    public static boolean isActive() {
        return ModSettings.get().isEnabled("rain_sleep");
    }
}
