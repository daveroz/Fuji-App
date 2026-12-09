package com.fujiapp.remote.ui;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.LruCache;


/**
 * The cards, as Nova draws them: flat #111, no light on them, no frost, no rim (until 3.0, panes of crystal lit from the
 * top left). The methods keep their old names and arguments, so everything that drew a card still does.
 */
final class Stage {
    private Stage() {}

    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(14);

    /**
     * A card's fill, in its shape ({@code radii}, 8 values in pixels): flat #111 at {@code opacity}. The light, the bass
     * and the spills of the old glass are no more. The canvas is left clipped to the shape for drawing more inside it
     * (call {@code c.restore()} after).
     */
    static void fill(Canvas c, RectF box, float[] radii, Scene scene, float opacity, float px, float bass, Spill[] spills) {
        Path shape = new Path();
        shape.addRoundRect(box, radii, Path.Direction.CW);
        c.save();
        c.clipPath(shape);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Scene.alpha(Theme.CARD, opacity));
        c.drawRect(box, p);
    }

    /** A widget card's fill ({@link #fill}, solid). */
    static void fill(Canvas c, RectF box, float[] radii, Scene scene, float px, float bass, Spill[] spills) {
        fill(c, box, radii, scene, 1f, px, bass, spills);
    }

    /** Light from a bright thing falling on a card: kept for the callers, drawn no more (Nova has no glow). */
    static final class Spill {
        final float x, y, r, strength;
        final int colour;

        Spill(float x, float y, float r, int colour, float strength) {
            this.x = x;
            this.y = y;
            this.r = r;
            this.colour = colour;
            this.strength = strength;
        }

        @Override
        public String toString() {
            return x + "," + y + "," + r + "," + colour + "," + strength;
        }
    }

    /** Draws nothing: Nova has no glow. */
    static void spill(Canvas c, float x0, float y0, Spill[] spills, float unit) {
    }

    /** A card's or a button's line: #333. */
    static final int EDGE = 0xFF333333;

    /** What was the glass's icy white: now ink (#F2F2F2), so the lines drawn from it are plain greys. */
    static final int ICE = 0xFFF2F2F2;
    /** What was the warm light at the far corner: now clay. */
    static final int WARM = 0xFFC18B68;

    /** A card's edge: none in Nova (cards are flat #111 on black). Kept for the callers. */
    static void rim(Canvas c, RectF box, float[] radii, float px) {
    }

    private static Bitmap clear;

    /** The frost: none in Nova. */
    static void grain(Canvas c, RectF box) {
    }

    /** The frost's shader: clear. */
    static Shader grainShader() {
        if (clear == null) clear = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        return new BitmapShader(clear, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
    }

    /** Eight equal corner radii. */
    static float[] round(float r) {
        return new float[]{r, r, r, r, r, r, r, r};
    }

    /**
     * A widget card's picture, {@code wDp} × {@code hDp} at {@code px} pixels per dp: its flat fill ({@link #fill}).
     * Drawn once per size.
     */
    static Bitmap panel(Scene scene, int wDp, int hDp, float px, float[] radiiDp, Spill[] spillsDp, boolean edged) {
        StringBuilder k = new StringBuilder("p|").append(wDp).append('x').append(hDp).append('|').append(px);
        for (float r : radiiDp) k.append(',').append(r);
        String key = k.toString();
        Bitmap hit = CACHE.get(key);
        if (hit != null) return hit;
        int w = Math.max(2, Math.round(wDp * px)), h = Math.max(2, Math.round(hDp * px));
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        float[] radii = new float[8];
        for (int i = 0; i < 8; i++) radii[i] = radiiDp[i] * px;
        Canvas c = new Canvas(b);
        fill(c, new RectF(0, 0, w, h), radii, scene, px, 0f, null);
        c.restore();
        CACHE.put(key, b);
        return b;
    }

    /** Just the edge, on a clear picture {@code w} × {@code h} pixels: clear, as Nova's cards have none. */
    static Bitmap edge(int w, int h, float[] radii, float px) {
        String key = "e|" + w + "x" + h;
        Bitmap hit = CACHE.get(key);
        if (hit != null) return hit;
        Bitmap b = Bitmap.createBitmap(Math.max(2, w), Math.max(2, h), Bitmap.Config.ARGB_8888);
        CACHE.put(key, b);
        return b;
    }
}
