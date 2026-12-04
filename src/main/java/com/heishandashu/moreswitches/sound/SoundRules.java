package com.heishandashu.moreswitches.sound;

import com.heishandashu.moreswitches.config.ModSettings;

public final class SoundRules {
    public static final String EXPLODE = "minecraft:entity.generic.explode";
    public static final String MINECART_RIDING = "minecraft:entity.minecart.riding";
    public static final String MINECART_INSIDE = "minecraft:entity.minecart.inside";
    public static final String MINECART_INSIDE_UNDERWATER = "minecraft:entity.minecart.inside.underwater";
    public static final String PISTON_EXTEND = "minecraft:block.piston.extend";
    public static final String PISTON_CONTRACT = "minecraft:block.piston.contract";

    private SoundRules() {
    }

    public static boolean blocked(String soundId) {
        if (soundId == null) {
            return false;
        } else {
            return switch (soundId) {
                case "minecraft:entity.generic.explode" -> ModSettings.get().isEnabled("tnt_sound_off");
                case "minecraft:entity.minecart.riding", "minecraft:entity.minecart.inside", "minecraft:entity.minecart.inside.underwater" -> ModSettings.get()
                    .isEnabled("minecart_sound_off");
                case "minecraft:block.piston.extend", "minecraft:block.piston.contract" -> ModSettings.get().isEnabled("piston_sound_off");
                default -> false;
            };
        }
    }

    public static boolean isKnown(String soundId) {
        if (soundId == null) {
            return false;
        } else {
            return switch (soundId) {
                case "minecraft:entity.generic.explode", "minecraft:entity.minecart.riding", "minecraft:entity.minecart.inside", "minecraft:entity.minecart.inside.underwater", "minecraft:block.piston.extend", "minecraft:block.piston.contract" -> true;
                default -> false;
            };
        }
    }

    public static boolean anyEnabled() {
        return ModSettings.get().isEnabled("tnt_sound_off")
            || ModSettings.get().isEnabled("minecart_sound_off")
            || ModSettings.get().isEnabled("piston_sound_off");
    }
}
