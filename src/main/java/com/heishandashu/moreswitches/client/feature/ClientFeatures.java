package com.heishandashu.moreswitches.client.feature;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.config.ModSettings;
import com.heishandashu.moreswitches.config.SwitchDefinition;
import com.heishandashu.moreswitches.config.SwitchIds;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

public final class ClientFeatures {
    private static final Map<String, ClientFeature> MODULES = new LinkedHashMap<>();
    private static FireworkCooldownModule fireworkCooldown;

    private ClientFeatures() {
    }

    public static void registerAll() {
        WindowLockModule windowLock = new WindowLockModule();
        fireworkCooldown = new FireworkCooldownModule();
        RainSleepModule rainSleep = new RainSleepModule();
        DropKeyModule dropKey = new DropKeyModule();
        FullscreenKeyModule fullscreenKey = new FullscreenKeyModule();
        EffectParticleModule effectParticles = new EffectParticleModule();
        LightPreviewOverlay lightPreview = new LightPreviewOverlay();
        MovingLightModule movingLight = new MovingLightModule();
        SimpleSwitchModule packWarning = new SimpleSwitchModule("resource_pack_warning_off");
        SimpleSwitchModule campfireSmoke = new SimpleSwitchModule("campfire_smoke_off");
        SimpleSwitchModule tutorial = new SimpleSwitchModule("tutorial_off");
        CarpetFakePlayerModule carpetFakePlayer = new CarpetFakePlayerModule();
        TotemRefillModule totemRefill = new TotemRefillModule();
        SimpleSwitchModule tntSound = new SimpleSwitchModule("tnt_sound_off");
        SimpleSwitchModule minecartSound = new SimpleSwitchModule("minecart_sound_off");
        SimpleSwitchModule pistonSound = new SimpleSwitchModule("piston_sound_off");
        MODULES.put("window_lock", windowLock);
        MODULES.put("firework_cooldown", fireworkCooldown);
        MODULES.put("rain_sleep", rainSleep);
        MODULES.put("drop_key_lock", dropKey);
        MODULES.put("fullscreen_key_lock", fullscreenKey);
        MODULES.put("effect_particles_off", effectParticles);
        MODULES.put("light_preview", lightPreview);
        MODULES.put("moving_light", movingLight);
        MODULES.put("resource_pack_warning_off", packWarning);
        MODULES.put("campfire_smoke_off", campfireSmoke);
        MODULES.put("tutorial_off", tutorial);
        MODULES.put("carpet_fake_player", carpetFakePlayer);
        MODULES.put("totem_refill", totemRefill);
        MODULES.put("tnt_sound_off", tntSound);
        MODULES.put("minecart_sound_off", minecartSound);
        MODULES.put("piston_sound_off", pistonSound);

        for (SwitchDefinition definition : SwitchIds.all()) {
            ClientFeature feature = MODULES.get(definition.id());
            if (feature == null) {
                MoreSwitchesMod.LOGGER.error("[{}] switch '{}' has no client module and will do nothing", "moreswitchtracker", definition.id());
            } else {
                feature.register(definition.id());
            }
        }
    }

    public static boolean isEnabled(String switchId) {
        return ModSettings.get().isEnabled(switchId);
    }

    public static void setEnabled(String switchId, boolean enabled) {
        ModSettings.get().setEnabled(switchId, enabled);
        ClientFeature feature = MODULES.get(switchId);
        if (feature != null) {
            feature.onEnabledChanged(enabled);
        } else {
            MoreSwitchesMod.LOGGER.error("[{}] flip of unknown switch '{}' was saved but not applied", "moreswitchtracker", switchId);
        }
    }

    public static boolean blocksItemUse(Minecraft minecraft, Player player, InteractionHand hand) {
        return fireworkCooldown == null ? false : fireworkCooldown.blocksUse(minecraft, player, hand);
    }
}
