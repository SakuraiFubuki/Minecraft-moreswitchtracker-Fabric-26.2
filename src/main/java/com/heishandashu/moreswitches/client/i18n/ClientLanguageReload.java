package com.heishandashu.moreswitches.client.i18n;

import com.heishandashu.moreswitches.i18n.ModLang;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public final class ClientLanguageReload implements ResourceManagerReloadListener {
    private ClientLanguageReload() {
    }

    public static ResourceManagerReloadListener listener() {
        return new ClientLanguageReload();
    }

    public void onResourceManagerReload(ResourceManager manager) {
        ModLang.reload(manager, Minecraft.getInstance().getLanguageManager().getSelected());
    }
}
