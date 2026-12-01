package com.spotifysync;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/** Small helper to print messages into the player's chat. */
public class Log {
    public static void chat(String msg) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.player.sendMessage(Text.literal("[SpotifySync] " + msg), false);
        else System.out.println("[SpotifySync] " + msg);
    }
}
