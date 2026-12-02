package com.thesilentdemon.aiempires.sim;

import com.thesilentdemon.aiempires.EmpireConfig;
import com.thesilentdemon.aiempires.data.EmpireStateStore;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Random;

public final class WorldSimulation {
    private static final Random RANDOM = new Random();
    private static final List<String> EVENTS = List.of(
            "The Cindercrest council has proposed a new trade agreement with Verdant Reach.",
            "A disagreement over a mountain pass has raised tensions between Duskhaven and Cindercrest.",
            "The Ashen Dominion has sent an envoy to the Overworld to discuss a trade route.",
            "The Astral Court has postponed a diplomatic meeting after a dispute between two advisers.",
            "Merchants from Verdant Reach report that a neighbouring civilization is changing its tariffs.",
            "Two royal advisers disagree about the next season's priorities. The debate is now part of the chronicle."
    );
    private static long ticks;

    private WorldSimulation() {}

    public static void tick(MinecraftServer server) {
        ticks++;
        if (EmpireConfig.sideStoryIntervalTicks <= 0 || ticks % EmpireConfig.sideStoryIntervalTicks != 0) return;
        String event = EVENTS.get(RANDOM.nextInt(EVENTS.size()));
        EmpireStateStore.addChronicle(event);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.literal("§8[Chronicle] §7" + event));
        }
        EmpireStateStore.save(server);
    }
}
