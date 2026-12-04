package com.heishandashu.moreswitches.client.feature;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.cooldown.CooldownClock;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class FireworkCooldownModule implements ClientFeature {
    private static final long COOLDOWN_MILLIS = 3000L;
    private static final int COOLDOWN_TICKS = 60;
    private static final CooldownClock CLOCK = new CooldownClock(3000L);
    private boolean active;

    @Override
    public void register(String switchId) {
        this.active = this.enabled(switchId);
        if (!this.active) {
            CLOCK.reset();
        }
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        this.active = enabled;
        if (!enabled) {
            CLOCK.reset();
        }
    }

    public boolean blocksUse(Minecraft minecraft, Player player, InteractionHand hand) {
        if (this.active && player != null) {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(Items.FIREWORK_ROCKET)) {
                return false;
            } else if (CLOCK.blockIfCooling(System.currentTimeMillis())) {
                MoreSwitchesMod.LOGGER.info("[{}] firework rocket blocked, {}s left", "moreswitchtracker", remainingSeconds());
                return true;
            } else {
                this.applyVisualCooldown(minecraft, stack);
                MoreSwitchesMod.LOGGER.info("[{}] firework rocket used, {}s cooldown started", "moreswitchtracker", 3L);
                return false;
            }
        } else {
            return false;
        }
    }

    public static int remainingSeconds() {
        return CLOCK.remainingSeconds(System.currentTimeMillis());
    }

    private void applyVisualCooldown(Minecraft minecraft, ItemStack stack) {
        if (minecraft.player != null) {
            minecraft.player.getCooldowns().addCooldown(stack, 60);
        }
    }
}
