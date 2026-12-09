package com.fujiapp.remote.ui;

import android.graphics.Color;

/**
 * Nova, as Worldly draws it (ported unchanged apart from the package; LotoLab lights it with Worldly's fixed ice
 * light). In Worldly's words:
 * <p>
 * The light of the Sound widget, as on the Deco launcher's stage: one colour, the primary colour of
 * what is playing (the album cover's, or the app's own), and the near-white of an LED's core. One
 * colour and white, never more: the colour's shades are the same light seen differently, deeper where
 * it scatters in the haze, hot (overexposed) at a lamp's core. Art with no real colour (grey, black or
 * white) gets a cool white.
 */
final class Scene {
    /** No real colour: the picture is grey, white or black. */
    static final int NONE = 0;

    final int key;
    final int led;
    /**
     * The key overexposed, as a bright light reads to the eye or a camera: the warm core of a lit lamp (for amber, a
     * saturated warm yellow), white-hot only at its very brightest. Its channels clip, so it isn't simply paler.
     */
    final int hot;
    /** The key, richer and a little deeper: light seen through the haze around a lamp (its bloom, halo and glow). */
    final int deep;
    /** Text in the light (labels, titles, "in 25 minutes"): the light's main colour, its middle one of three. */
    final int label;
    /**
     * The line colour, for structure (card edges, rules, ticks, the header's icons, section titles): the key paled
     * towards a warm white, so it follows the song (for amber it's the old gold) and still reads on black.
     */
    final int line;
    /** Quiet labels (what a value is, not the value: day names, "Market", a song's length): soft text, tinted by the key. */
    final int quiet;

    /**
     * A light of colour {@code key}, its shades by the three-colour rule (1.91), fitted to the reference picture's
     * glowing filaments: the hot core is the colour overexposed, as a camera sees a bright light (each channel times
     * 1.6, clipped, so the colour shifts toward its lighter neighbour: orange toward yellow, teal toward cyan) with a
     * third of white; the deep haze is the colour with more contrast and a little darker. For the picture's orange it
     * gives back the shades measured off it.
     */
    Scene(int key) {
        this(key, deepOf(key), hotOf(key));
    }

    /** The hot core of a light of colour {@code key} (see {@link #Scene(int)}). */
    static int hotOf(int key) {
        return mix(gain(key, 1.6f), Color.WHITE, 0.33f);
    }

    /** A light whose deep and hot shades are given rather than worked out from its key (Worldly's own, {@link #idle}). */
    private Scene(int key, int deep, int hot) {
        this(key, deep, hot, readable(mix(key | 0xFF000000, 0xFFF4EFE6, 0.3f), 0.42f),
                readable(mix(key | 0xFF000000, Theme.TEXT_SOFT, 0.62f), 0.5f));
    }

    /** A light with its line and quiet colours given too (Nova's own, {@link #idle}: the greys). */
    private Scene(int key, int deep, int hot, int line, int quiet) {
        this.key = key | 0xFF000000;
        this.led = mix(key, Color.WHITE, 0.88f);
        this.hot = hot | 0xFF000000;
        this.deep = deep | 0xFF000000;
        this.label = this.key;
        this.line = line | 0xFF000000;
        this.quiet = quiet | 0xFF000000;
    }

    /** The deep haze of a light of colour {@code key}: more contrast (each channel to the power 1.25), a little darker. */
    private static int deepOf(int key) {
        return Color.rgb(deepChannel(Color.red(key)), deepChannel(Color.green(key)), deepChannel(Color.blue(key)));
    }

    private static int deepChannel(int c) {
        return Math.round(0.93f * 255f * (float) Math.pow(c / 255f, 1.25f));
    }

    /**
     * Nova's accent, the driver display's one warm colour: clay (#C18B68) where something is chosen or live, a deeper
     * clay for its shadow, a pale clay at its brightest; structure in the greys (lines #B2B2B2, quiet labels #8F8F8F).
     * Until 3.0 it was Worldly's ice (#8FCBFF).
     */
    static final int IDLE = 0xFFC18B68, IDLE_DEEP = 0xFF8E6248, IDLE_HOT = 0xFFE6C7B1;

    /** Nova's own light: clay, on greys ({@link #IDLE}). */
    static Scene idle() {
        return new Scene(IDLE, IDLE_DEEP, IDLE_HOT, 0xFFB2B2B2, 0xFF8F8F8F);
    }

    /** A cool white, for apps and covers with no real colour of their own. */
    static Scene neutral() {
        return new Scene(0xFFD2DEEA);
    }

    /** The scene for a primary colour ({@link #NONE} for none): the colour lifted so it reads as light. */
    static Scene of(int primary) {
        if (primary == NONE) return neutral();
        float[] hsv = new float[3];
        Color.colorToHSV(primary, hsv);
        if (hsv[1] < 0.2f || hsv[2] < 0.12f) return neutral(); // grey, black or white
        hsv[1] = Math.max(0.55f, Math.min(0.85f, hsv[1]));
        hsv[2] = Math.max(0.92f, hsv[2]);
        return new Scene(Color.HSVToColor(hsv));
    }

    boolean sameAs(Scene other) {
        return other != null && key == other.key;
    }

    /** What a cached picture drawn in this light depends on: its colour. */
    String tag() {
        // its colour and hot shade (Worldly's own light gives its own), and the look: pictures aren't reused across them
        return Integer.toHexString(key) + "." + Integer.toHexString(hot) + Look.get().tag();
    }

    static int alpha(int colour, float a) {
        int value = Math.max(0, Math.min(255, Math.round(a * 255)));
        return (value << 24) | (colour & 0x00FFFFFF);
    }

    /** A colour {@code g} times as bright, each channel clipping at full, as an overexposed light does. */
    static int gain(int colour, float g) {
        return Color.rgb(Math.min(255, Math.round(Color.red(colour) * g)), Math.min(255, Math.round(Color.green(colour) * g)),
                Math.min(255, Math.round(Color.blue(colour) * g)));
    }

    /** A colour lifted toward white just enough to read on the night (relative luminance at least {@code least}). */
    static int readable(int colour, float least) {
        float l = luminance(colour);
        return l >= least ? colour : mix(colour, Color.WHITE, (least - l) / (1 - l));
    }

    static float luminance(int colour) {
        return 0.2126f * linear(Color.red(colour)) + 0.7152f * linear(Color.green(colour)) + 0.0722f * linear(Color.blue(colour));
    }

    private static float linear(int channel) {
        float c = channel / 255f;
        return c <= 0.04045f ? c / 12.92f : (float) Math.pow((c + 0.055f) / 1.055f, 2.4f);
    }

    static int mix(int from, int to, float f) {
        int r = Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * f);
        int g = Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * f);
        int b = Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * f);
        return Color.rgb(r, g, b);
    }
}
