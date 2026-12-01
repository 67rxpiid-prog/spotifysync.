package com.spotifysync;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public class SpotifySyncClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Keybinds.register();
        SpotifySyncCommand.register();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Poller.tick(Config.INSTANCE);
            Keybinds.tick(mc);
        });

        WorldRenderEvents.AFTER_ENTITIES.register(WorldTextRenderer::render);
    }
}
