package com.spotifysync;

import java.util.List;

/** Holds the latest poll results so the render and key handlers can read them. */
public class PlaybackState {
    public static volatile String trackId = null;
    public static volatile String title = "";
    public static volatile String artist = "";
    public static volatile int durationMs = 0;
    public static volatile int progressMs = 0;
    public static volatile long progressCapturedAt = 0L;
    public static volatile boolean playing = false;
    public static volatile List<LyricsService.Line> lyrics = List.of();
    public static volatile String currentLine = "";

    /** Estimated playback position right now, interpolated between polls. */
    public static int estimatedProgressMs() {
        if (!playing) return progressMs;
        return progressMs + (int) (System.currentTimeMillis() - progressCapturedAt);
    }
}
