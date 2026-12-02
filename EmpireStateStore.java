package com.thesilentdemon.aiempires.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.thesilentdemon.aiempires.AiEmpiresMod;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class EmpireStateStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile EmpireState state = new EmpireState();
    private static Path file;

    private EmpireStateStore() {}

    public static synchronized void load(MinecraftServer server) {
        file = server.getWorldPath(LevelResource.ROOT).resolve("ai_empires_state.json");
        try {
            if (Files.exists(file)) {
                EmpireState loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), EmpireState.class);
                state = loaded == null ? new EmpireState() : loaded;
            } else {
                state = new EmpireState();
            }
            AiEmpiresMod.LOGGER.info("Loaded AI Empires world state ({} chronicle entries).", state.chronicle.size());
        } catch (Exception e) {
            state = new EmpireState();
            AiEmpiresMod.LOGGER.error("Could not load AI Empires world state; starting a fresh state.", e);
        }
    }

    public static synchronized void save(MinecraftServer server) {
        if (file == null) file = server.getWorldPath(LevelResource.ROOT).resolve("ai_empires_state.json");
        try {
            Files.writeString(file, GSON.toJson(state), StandardCharsets.UTF_8);
        } catch (IOException e) {
            AiEmpiresMod.LOGGER.error("Could not save AI Empires world state.", e);
        }
    }

    public static synchronized void remember(String dimension, String speaker, String text) {
        state.recentMemory.add(new EmpireState.ChatMemoryLine(dimension, speaker, text, System.currentTimeMillis()));
        trim(state.recentMemory, 32);
    }

    public static synchronized List<EmpireState.ChatMemoryLine> memorySnapshot() {
        return List.copyOf(state.recentMemory);
    }

    public static synchronized void addChronicle(String event) {
        state.chronicle.add(event);
        trim(state.chronicle, 100);
    }

    public static synchronized List<String> chronicleSnapshot() {
        return List.copyOf(state.chronicle);
    }

    public static synchronized EmpireState state() { return state; }

    private static <T> void trim(List<T> list, int max) {
        while (list.size() > max) list.remove(0);
    }
}
