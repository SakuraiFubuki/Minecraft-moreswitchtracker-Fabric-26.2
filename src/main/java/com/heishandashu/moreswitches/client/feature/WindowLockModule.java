package com.heishandashu.moreswitches.client.feature;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.client.ClientTickHook;
import net.minecraft.client.Minecraft;

public final class WindowLockModule implements ClientFeature {
    private final GameWindowLock windowLock = new GameWindowLock();
    private boolean applied;
    private boolean tickHooked;

    @Override
    public void register(String switchId) {
        this.onEnabledChanged(this.enabled(switchId));
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (!enabled || !this.applied || !this.windowLock.isLocked() || !this.windowLock.isStillApplied()) {
            if (enabled || this.applied || this.windowLock.isLocked()) {
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.getWindow() == null) {
                    MoreSwitchesMod.LOGGER.warn("[{}] window lock: no window yet, the switch will apply on the first tick", "moreswitchtracker");
                    this.ensureTickHook();
                } else {
                    if (enabled) {
                        this.applied = this.windowLock.apply(minecraft.getWindow());
                        this.ensureTickHook();
                    } else {
                        this.windowLock.release();
                        this.applied = false;
                    }

                    MoreSwitchesMod.LOGGER
                        .info("[{}] switch '{}' -> {} (applied: {})", new Object[]{"moreswitchtracker", "window_lock", enabled, this.applied});
                }
            }
        }
    }

    private void ensureTickHook() {
        if (!this.tickHooked) {
            this.tickHooked = true;
            ClientTickHook.onEndTick(client -> {
                if (this.enabled("window_lock")) {
                    if (client.getWindow() != null) {
                        if (!this.windowLock.isLocked()) {
                            this.applied = this.windowLock.apply(client.getWindow());
                        } else {
                            if (!this.windowLock.isStillApplied()) {
                                this.windowLock.reapply();
                                MoreSwitchesMod.LOGGER.debug("[{}] window lock: the game had reset the window state -- re-applied", "moreswitchtracker");
                            }
                        }
                    }
                }
            });
        }
    }
}
