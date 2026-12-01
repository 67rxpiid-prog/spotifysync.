package com.spotifysync;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/** Arrow-key controls: Right = next, Left = previous, Up = replay, Down = toggle overlay. */
public class Keybinds {
    public static KeyBinding next, previous, replay, toggle;

    public static void register() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("spotifysync", "main"));

        next = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spotifysync.next", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT, category));
        previous = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spotifysync.previous", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT, category));
        replay = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spotifysync.replay", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UP, category));
        toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spotifysync.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_DOWN, category));
    }

    public static void tick(MinecraftClient mc) {
        Config config = Config.INSTANCE;
        if (config.refreshToken.isBlank()) return;

        while (next.wasPressed()) SpotifyApi.next(config);
        while (previous.wasPressed()) SpotifyApi.previous(config);
        while (replay.wasPressed()) SpotifyApi.seekToStart(config);
        while (toggle.wasPressed()) {
            config.enabled = !config.enabled;
            config.save();
            Log.chat("Lyrics overlay " + (config.enabled ? "enabled" : "disabled"));
        }
    }
}
