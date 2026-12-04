package com.heishandashu.tracker.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.heishandashu.tracker.TrackerMod;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.loader.api.FabricLoader;

public final class TrackerConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String FILE_NAME = "tracker.json";
    private static TrackerConfig instance;
    private Map<String, Boolean> features = new LinkedHashMap<>();
    private Map<String, String> values = new LinkedHashMap<>();
    private int configVersion = 1;

    private TrackerConfig() {
    }

    public static TrackerConfig get() {
        if (instance == null) {
            instance = load();
        }

        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("tracker.json");
    }

    public static TrackerConfig load() {
        TrackerConfig config = new TrackerConfig();
        Path path = file();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                if (root.has("configVersion")) {
                    config.configVersion = root.get("configVersion").getAsInt();
                }

                if (root.has("features") && root.get("features").isJsonObject()) {
                    JsonObject features = root.getAsJsonObject("features");

                    for (String key : features.keySet()) {
                        if (features.get(key).isJsonPrimitive()) {
                            config.features.put(key, features.get(key).getAsBoolean());
                        }
                    }
                }

                if (root.has("values") && root.get("values").isJsonObject()) {
                    JsonObject values = root.getAsJsonObject("values");

                    for (String keyx : values.keySet()) {
                        if (values.get(keyx).isJsonPrimitive()) {
                            config.values.put(keyx, values.get(keyx).getAsString());
                        }
                    }
                }
            } catch (Exception var9) {
                TrackerMod.LOGGER.warn("[tracker] could not read {} -- using defaults", path, var9);
            }
        }

        instance = config;
        return config;
    }

    public void save() {
        Path path = file();
        JsonObject root = new JsonObject();
        root.addProperty("configVersion", this.configVersion);
        JsonObject features = new JsonObject();

        for (Entry<String, Boolean> entry : this.features.entrySet()) {
            features.addProperty(entry.getKey(), entry.getValue());
        }

        root.add("features", features);
        if (!this.values.isEmpty()) {
            JsonObject values = new JsonObject();

            for (Entry<String, String> entry : this.values.entrySet()) {
                values.addProperty(entry.getKey(), entry.getValue());
            }

            root.add("values", values);
        }

        try {
            Files.createDirectories(path.getParent());

            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException var9) {
            TrackerMod.LOGGER.error("[tracker] could not write {}", path, var9);
        }
    }

    public boolean get(String id, boolean fallback) {
        Boolean value = this.features.get(id);
        return value != null ? value : fallback;
    }

    public boolean set(String id, boolean value) {
        Boolean previous = this.features.put(id, value);
        if (previous != null && previous == value) {
            return false;
        } else {
            this.save();
            return true;
        }
    }

    public void ensureKnown(String id, boolean fallback) {
        if (!this.features.containsKey(id)) {
            this.features.put(id, fallback);
            this.save();
        }
    }

    public String getValue(String key, String fallback) {
        String value = this.values.get(key);
        return value != null ? value : fallback;
    }

    public boolean setValue(String key, String value) {
        String previous = this.values.put(key, value);
        if (previous != null && previous.equals(value)) {
            return false;
        } else {
            this.save();
            return true;
        }
    }

    public boolean removeValue(String key) {
        if (this.values.remove(key) == null) {
            return false;
        } else {
            this.save();
            return true;
        }
    }
}
