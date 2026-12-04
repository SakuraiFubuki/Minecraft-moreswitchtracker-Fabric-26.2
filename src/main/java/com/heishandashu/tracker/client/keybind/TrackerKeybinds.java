package com.heishandashu.tracker.client.keybind;

import com.heishandashu.tracker.client.ui.TrackerSettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

public final class TrackerKeybinds {
    public static final Category CATEGORY = Category.register(Identifier.fromNamespaceAndPath("moreswitchtracker", "main"));
    // 同 SettingsKeybinds：26.3 的 14 是 SDL 扫描码的 K；26.2 用 InputConstants.KEY_K(75)。
    // （本类当前无人调用，修此常量是为了不留同类陷阱。）
    public static final KeyMapping OPEN_SETTINGS = KeyMappingHelper.registerKeyMapping(
        new KeyMapping("key.moreswitchtracker.open_settings", InputConstants.KEY_K, CATEGORY)
    );

    private TrackerKeybinds() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
            while (OPEN_SETTINGS.consumeClick()) {
                Screen current = client.gui.screen();
                if (!(current instanceof TrackerSettingsScreen)) {
                    client.gui.setScreen(new TrackerSettingsScreen(current));
                }
            }
        });
    }
}
