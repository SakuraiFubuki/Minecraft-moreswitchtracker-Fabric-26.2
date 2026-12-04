package com.heishandashu.moreswitches.client.ui;

import com.heishandashu.moreswitches.client.keybind.SettingsKeybinds;

final class SettingsHint {
    private SettingsHint() {
    }

    static String keyLabel() {
        return SettingsKeybinds.OPEN_SETTINGS.isUnbound() ? "?" : SettingsKeybinds.OPEN_SETTINGS.getTranslatedKeyMessage().getString();
    }
}
