package com.fujiapp.remote.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;
import android.widget.LinearLayout;

/**
 * Nova's tab bar ({@code dock}): black across the bottom of the screen under a 1 px #333 line, each tab an icon over
 * its word. Changing tab, a light glides along the top line from the old tab to the new one ({@link #glide}). Without
 * {@code dock}, a bar at the top of a screen: #111, square, a #333 line round it. (Until 3.0 frosted glass over the
 * page, blurred; the name stays.)
 */
final class GlassBar extends LinearLayout {
    private static final int LINE = 0xFF333333;
    private static final long GLIDE = 900;

    private final float px;
    private final boolean dock;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ValueAnimator gliding;
    /** The glide: where it is along the bar (a fraction of its width, its left edge) and how bright (0 to 1). */
    private float glideAt, glideAlpha;
    private int count = 1;

    /** A bar ({@code room}, what it used to float over, is no longer needed). */
    GlassBar(Context c, View room, float radiusDp) {
        this(c, room, radiusDp, false);
    }

    /** A bar; with {@code dock}, the tab bar across the bottom of the screen. */
    GlassBar(Context c, View room, float radiusDp, boolean dock) {
        super(c);
        this.dock = dock;
        this.px = c.getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
    }

    /** Kept for the callers: nothing shows through the bar now, so there's nothing to take in again. */
    void refresh() {
    }

    /**
     * The light gliding along the top line from tab {@code from} to tab {@code to} of {@code n}: in over the first
     * 15%, across by 70%, out by the end, 900 ms in all.
     */
    void glide(int from, int to, int n) {
        if (from == to || n <= 0) return;
        count = n;
        if (gliding != null) gliding.cancel();
        gliding = ValueAnimator.ofFloat(0f, 1f);
        gliding.setDuration(GLIDE);
        gliding.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        gliding.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            float move = Math.min(1f, t / 0.7f);
            glideAt = (from + (to - from) * move) / n;
            glideAlpha = t < 0.15f ? t / 0.15f : t > 0.7f ? 1f - (t - 0.7f) / 0.3f : 1f;
            invalidate();
        });
        gliding.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator a) {
                glideAlpha = 0;
                invalidate();
            }
        });
        gliding.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (gliding != null) gliding.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float line = Math.max(1f, Math.round(px)), in = line / 2;
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(dock ? Theme.BG : Theme.CARD);
        canvas.drawRect(0, 0, w, h, paint);
        paint.setColor(LINE);
        if (dock) {
            canvas.drawRect(0, 0, w, line, paint);
            if (glideAlpha > 0) { // white, clay at its middle, fading at its ends, 2 px, over the line
                float tw = (float) w / count, x = glideAt * w;
                paint.setShader(new LinearGradient(x, 0, x + tw, 0,
                        new int[]{0x00FFFFFF, 0xFFFFFFFF, Theme.CLAY, 0xFFFFFFFF, 0x00FFFFFF},
                        new float[]{0f, 0.3f, 0.5f, 0.7f, 1f}, Shader.TileMode.CLAMP));
                paint.setAlpha(Math.round(255 * glideAlpha));
                canvas.drawRect(x, 0, x + tw, 2 * line, paint);
                paint.setShader(null);
                paint.setAlpha(255);
            }
        } else {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(line);
            canvas.drawRect(in, in, w - in, h - in, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }
}
