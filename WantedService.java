package com.thesilentdemon.aiempires.wanted;

import com.thesilentdemon.aiempires.EmpireConfig;
import com.thesilentdemon.aiempires.data.EmpireState;
import com.thesilentdemon.aiempires.data.EmpireStateStore;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;

/**
 * Wanted/reputation foundation. The public API is ready for future crime and
 * reputation events. This prototype deliberately does not create armed pursuers.
 */
public final class WantedService {
    private static long tickCounter;

    private WantedService() {}

    public static void addHeat(ServerPlayer player, int amount) {
        if (amount <= 0) return;
        EmpireState state = EmpireStateStore.state();
        String id = player.getUUID().toString();
        int old = state.wantedStars.getOrDefault(id, 0);
        int next = Math.min(5, old + amount);
        state.wantedStars.put(id, next);
        state.lastWantedChange.put(id, System.currentTimeMillis());
        sync(player, next);
        player.sendSystemMessage(Component.literal("§cThe local authorities have noticed your actions."));
    }

    public static int getStars(UUID playerId) {
        return EmpireStateStore.state().wantedStars.getOrDefault(playerId.toString(), 0);
    }

    public static void tick(MinecraftServer server) {
        tickCounter++;
        if (tickCounter % 20 != 0) return;
        long now = System.currentTimeMillis();
        EmpireState state = EmpireStateStore.state();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            String id = player.getUUID().toString();
            int stars = state.wantedStars.getOrDefault(id, 0);
            if (stars <= 0) continue;
            long last = state.lastWantedChange.getOrDefault(id, now);
            long decayMs = Math.max(1, EmpireConfig.wantedDecayMinutes) * 60_000L;
            if (now - last >= decayMs) {
                int next = stars - 1;
                state.wantedStars.put(id, next);
                state.lastWantedChange.put(id, now);
                sync(player, next);
                player.sendSystemMessage(Component.literal(next == 0
                        ? "§aThe authorities have lost interest in you."
                        : "§eYour wanted level has decreased."));
            }
        }
    }

    private static void sync(ServerPlayer player, int stars) {
        player.sendSystemMessage(Component.literal("AIEMPIRES_WANTED:" + stars));
    }
}
