package com.example.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.InteractionHand;

public class ExampleModClient implements ClientModInitializer {
    private int swingTimer = 0;
    private int chatTimer = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) return;

            // 1. Oyna orqa fonda (background) bo'lganda pauza bo'lmasligi uchun
            if (client.options.pauseOnLostFocus) {
                client.options.pauseOnLostFocus = false;
            }

            // 2. Har 5 soniyada (100 tick) qo'lni silkitish (Swing Arm)
            swingTimer++;
            if (swingTimer >= 100) {
                client.player.swing(InteractionHand.MAIN_HAND);
                swingTimer = 0;
            }

            // 3. Har 30 soniyada (600 tick) chatga yozish
            chatTimer++;
            if (chatTimer >= 600) {
                if (client.player.connection != null) {
                    client.player.connection.sendChat("Salom, men shu yerdaman!");
                }
                chatTimer = 0;
            }
        });
    }
}
