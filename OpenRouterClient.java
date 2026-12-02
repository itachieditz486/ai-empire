package com.thesilentdemon.aiempires.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.thesilentdemon.aiempires.EmpireConfig;
import com.thesilentdemon.aiempires.data.EmpireState;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class OpenRouterClient {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(12)).build();

    private OpenRouterClient() {}

    public static CompletableFuture<String> ask(String target, String instruction, String player,
                                                  String dimension,
                                                  List<EmpireState.ChatMemoryLine> memory) {
        if (!EmpireConfig.aiEnabled || EmpireConfig.apiKey == null || EmpireConfig.apiKey.isBlank()) {
            return CompletableFuture.completedFuture(null);
        }

        JsonArray messages = new JsonArray();
        JsonObject system = new JsonObject();
        system.addProperty("role", "system");
        system.addProperty("content", systemPrompt(target, dimension));
        messages.add(system);

        for (EmpireState.ChatMemoryLine line : memory) {
            JsonObject item = new JsonObject();
            item.addProperty("role", line.speaker.equalsIgnoreCase(player) ? "user" : "assistant");
            item.addProperty("content", line.speaker + ": " + line.text);
            messages.add(item);
        }

        JsonObject current = new JsonObject();
        current.addProperty("role", "user");
        current.addProperty("content", player + " says: " + instruction);
        messages.add(current);

        JsonObject body = new JsonObject();
        body.addProperty("model", EmpireConfig.model);
        body.add("messages", messages);
        body.addProperty("temperature", 0.85);
        body.addProperty("max_tokens", 220);

        HttpRequest request = HttpRequest.newBuilder(URI.create("https://openrouter.ai/api/v1/chat/completions"))
                .timeout(Duration.ofSeconds(35))
                .header("Authorization", "Bearer " + EmpireConfig.apiKey)
                .header("Content-Type", "application/json")
                .header("HTTP-Referer", "https://github.com/TheSilentDemon/AI-Empires-SMP")
                .header("X-Title", "AI Empires SMP")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() < 200 || response.statusCode() >= 300) return null;
                    try {
                        JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
                        return root.getAsJsonArray("choices").get(0).getAsJsonObject()
                                .getAsJsonObject("message").get("content").getAsString().trim();
                    } catch (Exception ignored) {
                        return null;
                    }
                });
    }

    private static String systemPrompt(String target, String dimension) {
        String identity = target.equals("yassine")
                ? "You are Yassine, a thoughtful resident and adviser in the player's Minecraft civilization."
                : "You are the speaking representative of the player's empire council.";
        return identity + " You live in a fictional Minecraft civilization sandbox. "
                + "Speak naturally, briefly, and in character. Remember the shared conversation context. "
                + "Other nearby characters may hear the conversation, but only the addressed character replies. "
                + "The current dimension is " + dimension + ". "
                + "Important prototype limitation: do not claim to have physically moved, built, gathered, travelled, "
                + "or completed a task. You may discuss plans and acknowledge orders, but say clearly when a physical "
                + "action is not yet supported. Do not invent facts about unseen events. Keep replies under 65 words.";
    }
}
