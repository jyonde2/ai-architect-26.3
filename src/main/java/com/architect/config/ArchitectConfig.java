package com.architect.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ArchitectConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("ai-architect.json");
    public static String apiKey = "";

    private static class ConfigData {
        String apiKey = "";
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                ConfigData data = GSON.fromJson(Files.readString(CONFIG_PATH), ConfigData.class);
                if (data != null && data.apiKey != null) apiKey = data.apiKey;
            } catch (IOException ignored) {}
        } else {
            save();
        }
    }

    public static void save() {
        try {
            ConfigData data = new ConfigData();
            data.apiKey = apiKey;
            Files.writeString(CONFIG_PATH, GSON.toJson(data));
        } catch (IOException ignored) {}
    }
}