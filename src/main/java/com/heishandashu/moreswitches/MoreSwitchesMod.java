package com.heishandashu.moreswitches;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MoreSwitchesMod {
    public static final String MOD_ID = "moreswitchtracker";
    public static final Logger LOGGER = LoggerFactory.getLogger("MoreSwitchTracker");

    private MoreSwitchesMod() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("moreswitchtracker", path);
    }
}
