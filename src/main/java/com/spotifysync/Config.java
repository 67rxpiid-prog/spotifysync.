package com.spotifysync;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saved settings and tokens. Stored as JSON in the Minecraft config folder. */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("spotifysync.json");

    public String clientId = "";
    public String refreshToken = "";
    public String accessToken = "";
    public long accessTokenExpiresAt = 0L;

    // Appearance
    public String colorName = "CYAN";   // BLACK, WHITE, CYAN -- see TextColor.java
    public boolean altFont = true;      // use Minecraft's built-in alternate font
    public boolean enabled = true;

    public static Config INSTANCE = load();

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                return GSON.fromJson(Files.readString(FILE), Config.class);
            }
        } catch (Exception ignored) {}
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
