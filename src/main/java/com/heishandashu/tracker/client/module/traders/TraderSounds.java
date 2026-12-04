package com.heishandashu.tracker.client.module.traders;

import com.heishandashu.tracker.TrackerMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class TraderSounds {
    private static final Identifier SOUND_ID = Identifier.fromNamespaceAndPath("moreswitchtracker", "trader_spawn");
    private static final SoundEvent TRADER_SPAWN = SoundEvent.createVariableRangeEvent(SOUND_ID);

    private TraderSounds() {
    }

    public static void playSpawnAlert() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getSoundManager() != null) {
            WeighedSoundEvents registered = minecraft.getSoundManager().getSoundEvent(SOUND_ID);
            if (registered != null && registered != SoundManager.INTENTIONALLY_EMPTY_SOUND_EVENT) {
                TrackerMod.LOGGER.info("[tracker] trader alert sound requested ({}) -- registered", SOUND_ID);
            } else {
                TrackerMod.LOGGER.warn("[tracker] sound {} is NOT registered -- check assets/tracker/sounds.json and trader_spawn.ogg", SOUND_ID);
            }

            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(TRADER_SPAWN, 1.0F, 1.0F));
        }
    }
}
