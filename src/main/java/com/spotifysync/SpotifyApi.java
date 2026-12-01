package com.spotifysync;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

/** Talks to Spotify's Web API for "what's playing" and playback control. */
public class SpotifyApi {
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    public record NowPlaying(String trackId, String title, String artist, int durationMs, int progressMs, boolean playing) {}

    public static CompletableFuture<NowPlaying> currentlyPlaying(Config config) {
        HttpRequest req = HttpRequest.newBuilder(URI.create("https://api.spotify.com/v1/me/player/currently-playing"))
                .header("Authorization", "Bearer " + config.accessToken)
                .GET().build();

        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenApply(resp -> {
            if (resp.statusCode() == 204 || resp.body() == null || resp.body().isBlank()) return null;
            if (resp.statusCode() != 200) return null;
            JsonObject json = JsonParser.parseString(resp.body()).getAsJsonObject();
            if (!json.has("item") || json.get("item").isJsonNull()) return null;
            JsonObject item = json.getAsJsonObject("item");
            String title = item.get("name").getAsString();
            String artist = item.getAsJsonArray("artists").get(0).getAsJsonObject().get("name").getAsString();
            int duration = item.get("duration_ms").getAsInt();
            int progress = json.get("progress_ms").getAsInt();
            boolean playing = json.get("is_playing").getAsBoolean();
            return new NowPlaying(item.get("id").getAsString(), title, artist, duration, progress, playing);
        }).exceptionally(e -> null);
    }

    public static void next(Config config) { control(config, "POST", "/v1/me/player/next"); }
    public static void previous(Config config) { control(config, "POST", "/v1/me/player/previous"); }
    public static void seekToStart(Config config) { control(config, "PUT", "/v1/me/player/seek?position_ms=0"); }

    private static void control(Config config, String method, String path) {
        HttpRequest req = HttpRequest.newBuilder(URI.create("https://api.spotify.com" + path))
                .header("Authorization", "Bearer " + config.accessToken)
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();
        HTTP.sendAsync(req, HttpResponse.BodyHandlers.discarding())
                .exceptionally(e -> { e.printStackTrace(); return null; });
    }
}
