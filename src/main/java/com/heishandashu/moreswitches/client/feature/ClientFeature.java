package com.heishandashu.moreswitches.client.feature;

import com.heishandashu.moreswitches.config.ModSettings;

public interface ClientFeature {
    void register(String var1);

    void onEnabledChanged(boolean var1);

    default boolean enabled(String switchId) {
        return ModSettings.get().isEnabled(switchId);
    }
}
