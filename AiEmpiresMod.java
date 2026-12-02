package com.thesilentdemon.aiempires;

import com.thesilentdemon.aiempires.ai.ChatRouter;
import com.thesilentdemon.aiempires.data.EmpireStateStore;
import com.thesilentdemon.aiempires.sim.WorldSimulation;
import com.thesilentdemon.aiempires.wanted.WantedService;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AiEmpiresMod implements ModInitializer {
    public static final String MOD_ID = "ai_empires";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        EmpireConfig.load();

        ServerLifecycleEvents.SERVER_STARTED.register(EmpireStateStore::load);
        ServerLifecycleEvents.SERVER_STOPPING.register(EmpireStateStore::save);

        // The message remains ordinary public chat. The router only reacts when a
        // player explicitly addresses an NPC or their empire by name.
        ServerMessageEvents.CHAT_MESSAGE.register(ChatRouter::onChat);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            WorldSimulation.tick(server);
            WantedService.tick(server);
        });

        LOGGER.info("AI Empires SMP V0.1 initialized. Natural-language chat is enabled.");
    }
}
