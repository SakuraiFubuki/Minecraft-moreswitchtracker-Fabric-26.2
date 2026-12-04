package com.heishandashu.moreswitches.client.feature;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.carpet.CarpetConfig;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.level.storage.LevelResource;

public final class CarpetFakePlayerModule implements ClientFeature {
    private boolean active;

    @Override
    public void register(String switchId) {
        this.active = this.enabled(switchId);
        MoreSwitchesMod.LOGGER.info("[{}] switch '{}' starts {}", new Object[]{"moreswitchtracker", "carpet_fake_player", this.active ? "on" : "off"});
        if (this.active) {
            apply(true);
        }
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (this.active != enabled) {
            this.active = enabled;
            MoreSwitchesMod.LOGGER.info("[{}] switch '{}' -> {}", new Object[]{"moreswitchtracker", "carpet_fake_player", enabled});
            apply(enabled);
        }
    }

    private static void apply(boolean allow) {
        String value = allow ? "true" : "ops";
        Path global = FabricLoader.getInstance().getConfigDir().resolve("carpet").resolve("default_carpet.conf");
        int changed = 0;
        if (writeRule(global, value)) {
            changed++;
        }

        for (Path world : currentWorldConfigs()) {
            if (writeRule(world, value)) {
                changed++;
            }
        }

        if (changed == 0) {
            MoreSwitchesMod.LOGGER.warn("[{}] carpet: could not update any config file; is Carpet installed? Looked at {}", "moreswitchtracker", global);
        } else {
            MoreSwitchesMod.LOGGER
                .info(
                    "[{}] carpet: {} file(s) set to '{} {}'; takes effect next time a world loads",
                    new Object[]{"moreswitchtracker", changed, "commandPlayer", value}
                );
        }
    }

    private static List<Path> currentWorldConfigs() {
        List<Path> paths = new ArrayList<>(1);
        Minecraft minecraft = Minecraft.getInstance();
        IntegratedServer server = minecraft.getSingleplayerServer();
        if (server == null) {
            return paths;
        } else {
            try {
                paths.add(server.getWorldPath(LevelResource.ROOT).resolve("carpet.conf"));
            } catch (RuntimeException var4) {
                MoreSwitchesMod.LOGGER.warn("[{}] carpet: could not resolve the save directory yet", "moreswitchtracker", var4);
            }

            return paths;
        }
    }

    private static boolean writeRule(Path file, String value) {
        try {
            List<String> lines = Files.exists(file) ? Files.readAllLines(file, StandardCharsets.UTF_8) : List.of();
            List<String> updated = CarpetConfig.withRule(lines, value);
            if (updated.equals(lines)) {
                return false;
            } else {
                Files.createDirectories(file.getParent());
                Files.write(file, updated, StandardCharsets.UTF_8);
                return true;
            }
        } catch (IOException var4) {
            MoreSwitchesMod.LOGGER.warn("[{}] carpet: could not write {}", new Object[]{"moreswitchtracker", file, var4});
            return false;
        }
    }
}
