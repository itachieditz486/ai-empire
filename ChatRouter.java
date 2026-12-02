package com.thesilentdemon.aiempires.ai;

import com.thesilentdemon.aiempires.EmpireConfig;
import com.thesilentdemon.aiempires.data.EmpireState;
import com.thesilentdemon.aiempires.data.EmpireStateStore;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatRouter {
    private static final Pattern ADDRESS = Pattern.compile(
            "(?i)^\\s*(?:hey\\s+)?(yassine|my\\s+empire|my\\s+civilization|my\\s+great\\s+army|my\\s+kingdom|empire)\\b\\s*[,!:]?\\s*(.*)$"
    );
    private static final Map<UUID, Long> LAST_REQUEST = new ConcurrentHashMap<>();

    private ChatRouter() {}

    public static void onChat(net.minecraft.network.chat.PlayerChatMessage message,
                              ServerPlayer sender,
                              net.minecraft.network.chat.ChatType.Bound boundType) {
        String raw = message.getContent().getString().trim();
        if (raw.isEmpty()) return;

        String dimension = sender.level().dimension().location().toString();
        EmpireStateStore.remember(dimension, sender.getName().getString(), raw);

        Matcher matcher = ADDRESS.matcher(raw);
        if (!matcher.matches()) return;

        String target = matcher.group(1).toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        String instruction = matcher.group(2).trim();
        if (instruction.isBlank()) instruction = "Listen to the recent conversation and respond briefly.";

        long now = System.currentTimeMillis();
        long previous = LAST_REQUEST.getOrDefault(sender.getUUID(), 0L);
        if (now - previous < EmpireConfig.chatCooldownSeconds * 1000L) {
            sender.sendMessage(Component.literal("§7[AI Empires] Give the council a moment to think."), false);
            return;
        }
        LAST_REQUEST.put(sender.getUUID(), now);

        MinecraftServer server = sender.getServer();
        String finalInstruction = instruction;
        OpenRouterClient.ask(target, finalInstruction, sender.getName().getString(), dimension,
                EmpireStateStore.memorySnapshot())
                .whenComplete((reply, error) -> server.execute(() -> {
                    String answer = error == null && reply != null && !reply.isBlank()
                            ? reply : offlineReply(target, finalInstruction);
                    String speaker = target.equals("yassine") ? "Yassine" : "Empire Council";
                    EmpireStateStore.remember(dimension, speaker, answer);
                    broadcastToListeners(sender, "§6[" + speaker + "] §f" + answer);
                }));
    }

    private static void broadcastToListeners(ServerPlayer sender, String line) {
        double radiusSq = (double) EmpireConfig.listenerRadius * EmpireConfig.listenerRadius;
        for (ServerPlayer listener : sender.level().players()) {
            if (listener.distanceToSqr(sender) <= radiusSq) {
                listener.sendMessage(Component.literal(line), false);
            }
        }
    }

    private static String offlineReply(String target, String instruction) {
        if (!EmpireConfig.aiEnabled || EmpireConfig.apiKey.isBlank()) {
            return "I heard you. Add your OpenRouter key to config/ai-empires.json to enable dynamic AI dialogue. "
                    + "For now, I can keep this instruction in the world's shared memory.";
        }
        return "I heard your message, but the AI service could not answer just now. The conversation has been saved.";
    }
}
