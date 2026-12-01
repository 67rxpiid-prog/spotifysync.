package com.spotifysync;

/** The three selectable lyric colors. */
public enum TextColor {
    BLACK(0xFF1A1A1A),
    WHITE(0xFFF5F5F5),
    CYAN(0xFF00E5FF);

    public final int argb;
    TextColor(int argb) { this.argb = argb; }

    public static TextColor from(String name) {
        try { return TextColor.valueOf(name); } catch (Exception e) { return CYAN; }
    }
}
