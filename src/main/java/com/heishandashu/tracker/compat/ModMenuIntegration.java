package com.heishandashu.tracker.compat;

import com.heishandashu.moreswitches.client.ui.SettingsScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;

public final class ModMenuIntegration implements ModMenuApi {
    public ConfigScreenFactory<Screen> getModConfigScreenFactory() {
        return parent -> new SettingsScreen(parent);
    }
}
