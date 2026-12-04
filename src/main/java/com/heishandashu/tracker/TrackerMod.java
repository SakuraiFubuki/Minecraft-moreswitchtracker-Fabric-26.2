package com.heishandashu.tracker;

import com.heishandashu.tracker.module.TrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TrackerMod implements ModInitializer {
    public static final String MOD_ID = "moreswitchtracker";
    public static final Logger LOGGER = LoggerFactory.getLogger("moreswitchtracker");

    public void onInitialize() {
        TrackerModules.registerAll();
        TrackerModules.initializeCommon();
        TrackerModules.initializeServer();
        StringBuilder enabled = new StringBuilder();

        for (TrackerModule module : TrackerModules.all()) {
            if (enabled.length() > 0) {
                enabled.append(", ");
            }

            enabled.append(module.id()).append('=').append(TrackerModules.isEnabled(module) ? "on" : "off");
        }

        LOGGER.info("[{}] {} modules ready: {}", new Object[]{"moreswitchtracker", TrackerModules.all().size(), enabled});
    }
}
