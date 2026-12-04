package com.heishandashu.moreswitches.client.gui;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import net.minecraft.client.Minecraft;

public final class GuiScaleApplier {
    private static boolean pending;

    private GuiScaleApplier() {
    }

    public static void requestApply() {
        pending = true;
    }

    public static void applyIfPending() {
        if (pending) {
            pending = false;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null && minecraft.getWindow() != null) {
                minecraft.resizeGui();
                MoreSwitchesMod.LOGGER
                    .info(
                        "[{}] GUI scale applied: {}x (scaled {}x{})",
                        new Object[]{
                            "moreswitchtracker",
                            FreeGuiScale.active() ? FreeGuiScale.scale() : 0.0F,
                            minecraft.getWindow().getGuiScaledWidth(),
                            minecraft.getWindow().getGuiScaledHeight()
                        }
                    );
            }
        }
    }
}
