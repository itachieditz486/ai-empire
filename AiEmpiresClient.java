package com.thesilentdemon.aiempires.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;

public final class AiEmpiresClient implements ClientModInitializer {
    private static int wantedStars = 0;

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            String value = message.getString();
            if (value.startsWith("AIEMPIRES_WANTED:")) {
                try {
                    wantedStars = Math.max(0, Math.min(5,
                            Integer.parseInt(value.substring("AIEMPIRES_WANTED:".length()).trim())));
                } catch (NumberFormatException ignored) {
                    wantedStars = 0;
                }
                return false;
            }
            return true;
        });

        HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> {
            if (wantedStars <= 0) return;
            Minecraft client = Minecraft.getInstance();
            if (client.player == null) return;
            String label = "LAW  " + "★".repeat(wantedStars) + "☆".repeat(5 - wantedStars);
            guiGraphics.drawString(client.font, Component.literal(label), 8, 8, 0xFFFF5555, true);
        });
    }
}
