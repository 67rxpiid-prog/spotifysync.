package com.spotifysync;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/**
 * /spotifysync setclientid <id>
 * /spotifysync login
 * /spotifysync logout
 * /spotifysync color <black|white|cyan>
 * /spotifysync font <alt|default>
 */
public class SpotifySyncCommand {
    public static void register() {
        ClientCommandManager.DISPATCHER.register(literal("spotifysync")
                .then(literal("setclientid").then(argument("id", StringArgumentType.greedyString())
                        .executes(ctx -> {
                            Config.INSTANCE.clientId = StringArgumentType.getString(ctx, "id").trim();
                            Config.INSTANCE.save();
                            Log.chat("Client ID saved. Now run /spotifysync login");
                            return 1;
                        })))
                .then(literal("login").executes(ctx -> {
                    SpotifyAuth.login(Config.INSTANCE);
                    return 1;
                }))
                .then(literal("logout").executes(ctx -> {
                    Config.INSTANCE.refreshToken = "";
                    Config.INSTANCE.accessToken = "";
                    Config.INSTANCE.save();
                    Log.chat("Logged out.");
                    return 1;
                }))
                .then(literal("color").then(argument("name", StringArgumentType.word())
                        .executes(ctx -> {
                            Config.INSTANCE.colorName = StringArgumentType.getString(ctx, "name").toUpperCase();
                            Config.INSTANCE.save();
                            Log.chat("Color set to " + Config.INSTANCE.colorName);
                            return 1;
                        })))
                .then(literal("font").then(argument("name", StringArgumentType.word())
                        .executes(ctx -> {
                            Config.INSTANCE.altFont = StringArgumentType.getString(ctx, "name").equalsIgnoreCase("alt");
                            Config.INSTANCE.save();
                            Log.chat("Font set to " + (Config.INSTANCE.altFont ? "alt" : "default"));
                            return 1;
                        }))));
    }
}
