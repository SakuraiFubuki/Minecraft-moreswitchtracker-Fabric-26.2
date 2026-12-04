package com.heishandashu.moreswitches.client;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.client.feature.ClientFeatures;
import com.heishandashu.moreswitches.client.gui.FreeGuiScale;
import com.heishandashu.moreswitches.client.gui.GuiScaleApplier;
import com.heishandashu.moreswitches.client.healthbar.HealthBarOverlay;
import com.heishandashu.moreswitches.client.keybind.SettingsKeybinds;
import com.heishandashu.moreswitches.client.ui.SettingsScreen;
import com.heishandashu.moreswitches.config.ModSettings;
import com.heishandashu.moreswitches.config.SwitchIds;
import com.heishandashu.tracker.client.diagnostic.RenderWatchdog;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class MoreSwitchesClient {
    private static final int DEBUG_OPEN_DELAY_TICKS = 80;
    private static final String DEBUG_OPEN_PROPERTY = "moreswitchtracker.debugOpenSettings";
    private static final String DEBUG_GUI_SCALE_PROPERTY = "moreswitchtracker.debugGuiScale";

    private MoreSwitchesClient() {
    }

    public static void initializeClient() {
        ClientFeatures.registerAll();
        SettingsKeybinds.register();
        HealthBarOverlay.register();
        RenderWatchdog.start();
        ClientTickHook.onEndTick(client -> GuiScaleApplier.applyIfPending());
        MoreSwitchesMod.LOGGER.info("[{}] client ready -- {} More Switches modules", "moreswitchtracker", SwitchIds.all().size());
        String debugScale = System.getProperty("moreswitchtracker.debugGuiScale");
        if (debugScale != null && !debugScale.isBlank()) {
            FreeGuiScale.setScale(Float.parseFloat(debugScale.trim()));
            ClientTickHook.onEndTick(
                new Consumer<Minecraft>() {
                    private int ticks;

                    public void accept(Minecraft client) {
                        if (this.ticks++ == 20) {
                            client.resizeGui();
                            MoreSwitchesMod.LOGGER
                                .info(
                                    "[{}] debug: free GUI scale = {} (scaled {}x{})",
                                    new Object[]{
                                        "moreswitchtracker",
                                        FreeGuiScale.scale(),
                                        client.getWindow().getGuiScaledWidth(),
                                        client.getWindow().getGuiScaledHeight()
                                    }
                                );
                        }
                    }
                }
            );
        }

        if (Boolean.getBoolean("moreswitchtracker.debugOpenSettings")) {
            ClientTickHook.onEndTick(
                new Consumer<Minecraft>() {
                    private int ticks;

                    public void accept(Minecraft client) {
                        if (this.ticks++ >= 80) {
                            Screen current = client.gui.screen();
                            if (!(current instanceof SettingsScreen)) {
                                MoreSwitchesMod.LOGGER
                                    .info(
                                        "[{}] debug: opening the settings screen (was: {})",
                                        "moreswitchtracker",
                                        current == null ? "null" : current.getClass().getName()
                                    );
                                client.gui.setScreen(new SettingsScreen(current));
                            }
                        }
                    }
                }
            );
        }

        restoreSavedGuiScale();
    }

    private static void restoreSavedGuiScale() {
        float saved = ModSettings.get().guiScale();
        if (!(saved <= 0.0F)) {
            FreeGuiScale.setScale(saved);
            ClientTickHook.onEndTick(new Consumer<Minecraft>() {
                private int ticks;

                public void accept(Minecraft client) {
                    if (this.ticks++ == 1) {
                        GuiScaleApplier.requestApply();
                        MoreSwitchesMod.LOGGER.info("[{}] free GUI scale restored: {}x", "moreswitchtracker", FreeGuiScale.scale());
                    }
                }
            });
        }
    }
}
