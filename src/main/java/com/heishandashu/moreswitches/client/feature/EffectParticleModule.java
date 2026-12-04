package com.heishandashu.moreswitches.client.feature;

import com.heishandashu.moreswitches.MoreSwitchesMod;

public final class EffectParticleModule implements ClientFeature {
    private boolean active;

    @Override
    public void register(String switchId) {
        this.active = this.enabled(switchId);
        MoreSwitchesMod.LOGGER.info("[{}] switch '{}' starts {}", new Object[]{"moreswitchtracker", "effect_particles_off", this.active ? "on" : "off"});
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (this.active != enabled) {
            this.active = enabled;
            MoreSwitchesMod.LOGGER.info("[{}] switch '{}' -> {}", new Object[]{"moreswitchtracker", "effect_particles_off", enabled});
        }
    }
}
