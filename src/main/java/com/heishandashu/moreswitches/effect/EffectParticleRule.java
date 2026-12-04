package com.heishandashu.moreswitches.effect;

import com.heishandashu.moreswitches.config.ModSettings;

public final class EffectParticleRule {
    private EffectParticleRule() {
    }

    public static boolean blocksEffectParticles() {
        return blocksEffectParticles(isActive());
    }

    public static boolean blocksEffectParticles(boolean switchOn) {
        return switchOn;
    }

    public static boolean isActive() {
        return ModSettings.get().isEnabled("effect_particles_off");
    }
}
