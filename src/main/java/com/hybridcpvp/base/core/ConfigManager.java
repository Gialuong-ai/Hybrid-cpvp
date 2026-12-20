package com.hybridcpvp.base.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads and saves which modules are enabled to a single JSON file in the
 * Fabric config directory ({@code config/hybrid-cpvp-base.json}).
 *
 * <p>Deliberately minimal: one boolean per module id. A per-module settings
 * map (sliders, ranges, toggles beyond on/off) can be layered on top of this
 * later — e.g. a {@code "settings"} object keyed the same way as
 * {@code "modules"} — without breaking this file format, since old files
 * simply won't have the new key yet.</p>
 */
public final class ConfigManager {

    private static final ConfigManager INSTANCE = new ConfigManager();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String MODULES_KEY = "modules";

    private final Path configPath =
            FabricLoader.getInstance().getConfigDir().resolve("hybrid-cpvp-base.json");

    private ConfigManager() {
    }

    public static ConfigManager get() {
        return INSTANCE;
    }

    /** Reads saved enabled/disabled state into every currently registered module. */
    public void load() {
        if (!Files.exists(configPath)) {
            return;
        }

        try {
            String raw = Files.readString(configPath, StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(raw).getAsJsonObject();

            if (!root.has(MODULES_KEY)) {
                return;
            }

            JsonObject modulesJson = root.getAsJsonObject(MODULES_KEY);
            for (Module module : ModuleManager.get().getAll()) {
                if (modulesJson.has(module.getId())) {
                    module.setEnabled(modulesJson.get(module.getId()).getAsBoolean());
                }
            }
        } catch (IOException | RuntimeException e) {
            // Corrupt or unreadable config: fall back to defaults rather than crash startup.
            System.err.println("[hybrid-cpvp-base] Failed to load config, using defaults: " + e);
        }
    }

    /** Writes every registered module's current enabled/disabled state to disk. */
    public void save() {
        JsonObject modulesJson = new JsonObject();
        for (Module module : ModuleManager.get().getAll()) {
            modulesJson.addProperty(module.getId(), module.isEnabled());
        }

        JsonObject root = new JsonObject();
        root.add(MODULES_KEY, modulesJson);

        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[hybrid-cpvp-base] Failed to save config: " + e);
        }
    }
}
