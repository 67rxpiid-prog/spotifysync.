package com.spotifysync;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fetches synced lyrics from lrclib.net (a free, open, community-sourced
 * lyrics database; no login or API key needed) and parses the LRC timing
 * format into a list of (timestampMs, line).
 */
public class LyricsService {
    public record Line(int timeMs, String text) {}

    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final Pattern TIME = Pattern.compile("\\[(\\d{2}):(\\d{2})\\.(\\d{2,3})]");

    public static CompletableFuture<List<Line>> fetch(String title, String artist, int durationMs) {
        String url = "https://lrclib.net/api/get"
                + "?track_name=" + enc(title)
                + "&artist_name=" + enc(artist)
                + "&duration=" + (durationMs / 1000);

        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", "SpotifySync-MinecraftMod/1.0")
                .GET().build();

        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenApply(resp -> {
            if (resp.statusCode() != 200) return List.<Line>of();
            JsonObject json = JsonParser.parseString(resp.body()).getAsJsonObject();
            if (!json.has("syncedLyrics") || json.get("syncedLyrics").isJsonNull()) return List.<Line>of();
            return parse(json.get("syncedLyrics").getAsString());
        }).exceptionally(e -> List.of());
    }

    private static List<Line> parse(String lrc) {
        List<Line> lines = new ArrayList<>();
        for (String raw : lrc.split("\n")) {
            Matcher m = TIME.matcher(raw);
            if (!m.find()) continue;
            int min = Integer.parseInt(m.group(1));
            int sec = Integer.parseInt(m.group(2));
            String fracStr = m.group(3);
            int frac = Integer.parseInt(fracStr);
            int fracMs = fracStr.length() == 2 ? frac * 10 : frac;
            int timeMs = min * 60_000 + sec * 1000 + fracMs;
            String text = raw.substring(m.end()).trim();
            lines.add(new Line(timeMs, text));
        }
        lines.sort((a, b) -> Integer.compare(a.timeMs(), b.timeMs()));
        return lines;
    }

    /** Returns the line that should be showing at this point in the song, or "" if none yet. */
    public static String currentLine(List<Line> lines, int progressMs) {
        String current = "";
        for (Line l : lines) {
            if (l.timeMs() <= progressMs) current = l.text();
            else break;
        }
        return current;
    }

    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
}
