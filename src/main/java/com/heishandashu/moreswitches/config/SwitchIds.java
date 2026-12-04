package com.heishandashu.moreswitches.config;

import java.util.List;

public final class SwitchIds {
    public static final String WINDOW_LOCK = "window_lock";
    public static final String FIREWORK_COOLDOWN = "firework_cooldown";
    public static final String RAIN_SLEEP = "rain_sleep";
    public static final String DROP_KEY_LOCK = "drop_key_lock";
    public static final String FULLSCREEN_KEY_LOCK = "fullscreen_key_lock";
    public static final String EFFECT_PARTICLES_OFF = "effect_particles_off";
    public static final String LIGHT_PREVIEW = "light_preview";
    public static final String MOVING_LIGHT = "moving_light";
    public static final String RESOURCE_PACK_WARNING_OFF = "resource_pack_warning_off";
    public static final String CAMPFIRE_SMOKE_OFF = "campfire_smoke_off";
    public static final String TUTORIAL_OFF = "tutorial_off";
    public static final String CARPET_FAKE_PLAYER = "carpet_fake_player";
    public static final String TOTEM_REFILL = "totem_refill";
    public static final String TNT_SOUND_OFF = "tnt_sound_off";
    public static final String MINECART_SOUND_OFF = "minecart_sound_off";
    public static final String PISTON_SOUND_OFF = "piston_sound_off";
    private static final List<SwitchDefinition> ALL = List.of(
        new SwitchDefinition("window_lock", false),
        new SwitchDefinition("firework_cooldown", false),
        new SwitchDefinition("rain_sleep", false),
        new SwitchDefinition("drop_key_lock", false),
        new SwitchDefinition("fullscreen_key_lock", false),
        new SwitchDefinition("effect_particles_off", false),
        new SwitchDefinition("light_preview", false),
        new SwitchDefinition("moving_light", false),
        new SwitchDefinition("resource_pack_warning_off", false),
        new SwitchDefinition("campfire_smoke_off", false),
        new SwitchDefinition("tutorial_off", false),
        new SwitchDefinition("carpet_fake_player", false),
        new SwitchDefinition("totem_refill", false),
        new SwitchDefinition("tnt_sound_off", false),
        new SwitchDefinition("minecart_sound_off", false),
        new SwitchDefinition("piston_sound_off", false)
    );

    private SwitchIds() {
    }

    public static List<SwitchDefinition> all() {
        return ALL;
    }
}
