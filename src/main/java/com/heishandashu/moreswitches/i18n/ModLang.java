package com.heishandashu.moreswitches.i18n;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.config.ModSettings;
import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public final class ModLang {
    public static final String ZH_CN = "zh_cn";
    public static final String EN_US = "en_us";
    private static final List<String> SUPPORTED = List.of("zh_cn", "en_us");
    private static final Map<String, Map<String, String>> TABLES = new HashMap<>();
    private static String gameLanguage = "en_us";
    private static boolean loaded;

    private ModLang() {
    }

    public static void ensureLoaded() {
        if (!loaded) {
            Minecraft minecraft = Minecraft.getInstance();
            ResourceManager manager = minecraft.getResourceManager();
            if (manager != null) {
                reload(manager, minecraft.getLanguageManager().getSelected());
            }
        }
    }

    public static void reload(ResourceManager manager, String gameLanguageCode) {
        gameLanguage = normalise(gameLanguageCode);
        TABLES.clear();

        for (String code : SUPPORTED) {
            TABLES.put(code, readTable(manager, code));
        }

        loaded = true;
        MoreSwitchesMod.LOGGER
            .info("[{}] language tables loaded (game language: {}, {} entries)", new Object[]{"moreswitchtracker", gameLanguage, TABLES.get("en_us").size()});
    }

    public static String activeLanguage() {
        ensureLoaded();
        String choice = ModSettings.get().language();
        if ("auto".equals(choice)) {
            return "zh_cn".equals(gameLanguage) ? "zh_cn" : "en_us";
        } else {
            return choice;
        }
    }

    public static String gameLanguage() {
        ensureLoaded();
        return gameLanguage;
    }

    public static String text(String key) {
        return text(activeLanguage(), key);
    }

    public static String text(String language, String key) {
        ensureLoaded();
        Map<String, String> table = TABLES.get(language);
        if (table != null) {
            String value = table.get(key);
            if (value != null) {
                return value;
            }
        }

        Map<String, String> english = TABLES.get("en_us");
        if (english != null) {
            String value = english.get(key);
            if (value != null) {
                return value;
            }
        }

        return key;
    }

    public static String switchName(String switchId, boolean fromGameLanguage) {
        return text(fromGameLanguage ? gameLanguage() : activeLanguage(), switchKey(switchId, "name"));
    }

    public static String switchDescription(String switchId, boolean fromGameLanguage) {
        return text(fromGameLanguage ? gameLanguage() : activeLanguage(), switchKey(switchId, "desc"));
    }

    private static String switchKey(String switchId, String field) {
        return "moreswitchtracker.switch." + switchId + "." + field;
    }

    private static String normalise(String code) {
        if (code == null) {
            return "en_us";
        } else {
            return code.trim().toLowerCase().startsWith("zh") ? "zh_cn" : "en_us";
        }
    }

    private static Map<String, String> readTable(ResourceManager manager, String code) {
        Identifier resourceId = MoreSwitchesMod.id("lang/" + code + ".json");
        Map<String, String> table = new HashMap<>();

        try {
            for (Resource resource : manager.getResourceStack(resourceId)) {
                try (Reader reader = resource.openAsReader()) {
                    JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

                    for (String key : root.keySet()) {
                        if (root.get(key).isJsonPrimitive()) {
                            table.put(key, root.get(key).getAsString());
                        }
                    }
                }
            }
        } catch (Exception var13) {
            MoreSwitchesMod.LOGGER.error("[{}] could not read language file {}", new Object[]{"moreswitchtracker", resourceId, var13});
        }

        return table;
    }
}
