package com.heishandashu.tracker;

import com.heishandashu.moreswitches.client.MoreSwitchesClient;
import com.heishandashu.tracker.client.command.TrackerClientCommands;
import com.heishandashu.tracker.client.module.ClientTrackerModules;
import net.fabricmc.api.ClientModInitializer;

public class TrackerClient implements ClientModInitializer {
    public void onInitializeClient() {
        ClientTrackerModules.registerAll();
        ClientTrackerModules.initializeClient();
        TrackerClientCommands.register();
        MoreSwitchesClient.initializeClient();
        TrackerMod.LOGGER.info("[{}] client ready -- three tabs, default key: J", "moreswitchtracker");
    }
}
