package com.heishandashu.moreswitches.client.feature;

import com.heishandashu.moreswitches.MoreSwitchesMod;

public final class SimpleSwitchModule implements ClientFeature {
    private final String switchId;
    private boolean active;

    public SimpleSwitchModule(String switchId) {
        this.switchId = switchId;
    }

    @Override
    public void register(String boundSwitchId) {
        this.active = this.enabled(boundSwitchId);
        MoreSwitchesMod.LOGGER.info("[{}] switch '{}' starts {}", new Object[]{"moreswitchtracker", this.switchId, this.active ? "on" : "off"});
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (this.active != enabled) {
            this.active = enabled;
            MoreSwitchesMod.LOGGER.info("[{}] switch '{}' -> {}", new Object[]{"moreswitchtracker", this.switchId, enabled});
        }
    }
}
