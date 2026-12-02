package com.thesilentdemon.aiempires;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class EmpireConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ai-empires.json");

    public static volatile String apiKey = "";
    public static volatile String model = "openai/gpt-4o-mini";
    public static volatile boolean aiEnabled = true;
    public static volatile int chatCooldownSeconds = 4;
    public static volatile int listenerRadius = 48;
    public static volatile int sideStoryIntervalTicks = 12000;
    public static volatile int wantedDecayMinutes = 8;

    private EmpireConfig() {}

    public static void load() {
        try {
            if (!Files.exists(FILE)) {
                save();
                return;
            }
            JsonObject json = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), JsonObject.class);
            if (json == null) return;
            apiKey = string(json, "openrouter_api_key", apiKey);
            model = string(json, "model", model);
            aiEnabled = bool(json, "ai_enabled", aiEnabled);
            chatCooldownSeconds = integer(json, "chat_cooldown_seconds", chatCooldownSeconds);
            listenerRadius = integer(json, "listener_radius_blocks", listenerRadius);
            sideStoryIntervalTicks = integer(json, "side_story_interval_ticks", sideStoryIntervalTicks);
            wantedDecayMinutes = integer(json, "wanted_decay_minutes", wantedDecayMinutes);
        } catch (Exception e) {
            AiEmpiresMod.LOGGER.error("Could not read config/ai-empires.json", e);
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("openrouter_api_key", apiKey);
        json.addProperty("model", model);
        json.addProperty("ai_enabled", aiEnabled);
        json.addProperty("chat_cooldown_seconds", chatCooldownSeconds);
        json.addProperty("listener_radius_blocks", listenerRadius);
        json.addProperty("side_story_interval_ticks", sideStoryIntervalTicks);
        json.addProperty("wanted_decay_minutes", wantedDecayMinutes);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(json), StandardCharsets.UTF_8);
        } catch (IOException e) {
            AiEmpiresMod.LOGGER.error("Could not save config/ai-empires.json", e);
        }
    }

    private static String string(JsonObject o, String key, String fallback) {
        return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : fallback;
    }
    private static boolean bool(JsonObject o, String key, boolean fallback) {
        return o.has(key) ? o.get(key).getAsBoolean() : fallback;
    }
    private static int integer(JsonObject o, String key, int fallback) {
        return o.has(key) ? o.get(key).getAsInt() : fallback;
    }
}
