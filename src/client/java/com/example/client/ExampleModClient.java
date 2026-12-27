package com.example.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class ExampleModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options.pauseOnLostFocus) {
                client.options.pauseOnLostFocus = false;
            }
            BackgroundBotManager.tickAll();
        });
    }
}
