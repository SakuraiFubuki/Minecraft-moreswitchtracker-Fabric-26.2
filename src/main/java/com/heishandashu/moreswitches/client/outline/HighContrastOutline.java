package com.heishandashu.moreswitches.client.outline;

import com.heishandashu.moreswitches.config.ModSettings;
import com.heishandashu.moreswitches.config.OutlineColorStyle;
import net.minecraft.client.Minecraft;

public final class HighContrastOutline {
    public static final int VANILLA_COLOR = -11010079;

    private HighContrastOutline() {
    }

    public static boolean customColorSelected() {
        return ModSettings.get().outlineColor().overridesVanilla();
    }

    public static int colorFor(int vanillaColor) {
        if (vanillaColor != -11010079) {
            return vanillaColor;
        } else {
            OutlineColorStyle style = ModSettings.get().outlineColor();
            return style.overridesVanilla() ? style.argb() : vanillaColor;
        }
    }

    public static boolean enabled() {
        return Boolean.TRUE.equals(Minecraft.getInstance().options.highContrastBlockOutline().get());
    }

    public static void setEnabled(boolean value) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.options.highContrastBlockOutline().set(value);
        minecraft.options.save();
    }
}
