package com.spotifysync;

import java.util.List;

/** Polls Spotify every few seconds and keeps PlaybackState up to date. */
public class Poller {
    private static int tickCounter = 0;
    private static final int POLL_EVERY_TICKS = 60; // ~3 seconds

    public static void tick(Config config) {
        if (!config.enabled || config.refreshToken.isBlank()) return;
        tickCounter++;
        if (tickCounter < POLL_EVERY_TICKS) {
            updateCurrentLine();
            return;
        }
        tickCounter = 0;

        SpotifyAuth.ensureFreshToken(config).thenAccept(ok -> {
            if (!ok) return;
            SpotifyApi.currentlyPlaying(config).thenAccept(np -> {
                if (np == null) {
                    PlaybackState.trackId = null;
                    PlaybackState.currentLine = "";
                    return;
                }
                PlaybackState.playing = np.playing();
                PlaybackState.progressMs = np.progressMs();
                PlaybackState.progressCapturedAt = System.currentTimeMillis();

                boolean newTrack = !np.trackId().equals(PlaybackState.trackId);
                PlaybackState.trackId = np.trackId();
                PlaybackState.title = np.title();
                PlaybackState.artist = np.artist();
                PlaybackState.durationMs = np.durationMs();

                if (newTrack) {
                    PlaybackState.lyrics = List.of();
                    LyricsService.fetch(np.title(), np.artist(), np.durationMs())
                            .thenAccept(lines -> PlaybackState.lyrics = lines);
                }
            });
        });
    }

    private static void updateCurrentLine() {
        List<LyricsService.Line> lines = PlaybackState.lyrics;
        if (lines.isEmpty()) { PlaybackState.currentLine = ""; return; }
        PlaybackState.currentLine = LyricsService.currentLine(lines, PlaybackState.estimatedProgressMs());
    }
}
