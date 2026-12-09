package com.fujiapp.remote.ui;

import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * What a camera did to light (strikes, reflections, halation, glints), as the glass look drew it until 3.0. Nova, the
 * driver display, has none of it: things read by 1 px lines on black. The methods stay, drawing nothing, so the code
 * that called them needn't change.
 */
final class Optics {
    private Optics() {}

    /** Halation's colour, kept for the callers. */
    static final int HALATION = 0xFFC18B68;

    static void star(Canvas c, float x, float y, float reach, float px, int colour, float strength) {
    }

    static void star(Canvas c, float x, float y, float reach, float px, int colour, int streak, float strength) {
    }

    static void star(Canvas c, float x, float y, float reach, float px, int colour, int streak, float strength,
                     boolean spikes) {
    }

    static void reflection(Canvas c, RectF box, float strength) {
    }

    static void catchlight(Canvas c, RectF box, Path edge, float r, float in, float px, int colour, float strength) {
    }

    static void glint(Canvas c, RectF box, float r, float in, float px, float strength) {
    }

    static void bendLight(Canvas c, RectF box, Path edge, float r, float in, float px, int colour, float strength,
                          boolean far) {
    }

    static void catchlight(Canvas c, RectF box, Path edge, float r, float in, float px, int colour, int streak,
                           float strength, boolean far) {
    }
}
