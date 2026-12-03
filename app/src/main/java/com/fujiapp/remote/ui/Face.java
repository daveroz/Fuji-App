package com.fujiapp.remote.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Nova, as Worldly draws it (ported unchanged apart from the package; Fuji Remote lights it with Worldly's fixed ice
 * light). In Worldly's words:
 * <p>
 * A pair of robot eyes at the top of the app's pages and the converter, in the widget's mood-icon white. Since 2.48 they
 * are the user's reference sheets of a desk robot's eyes, as they are: each expression's two eyes traced from the
 * sheets as outlines (assets/eyes.bin, made by tools/eyes), their sizes, slants, corners, domes and bowls and where they
 * sit, and the eyes morph from one to the next point by point. They blink as the robot does, both squeezing into one
 * long line and opening again, glance about, think looking up, roll when dizzy, nod off when left alone and wake up
 * surprised. {@link #flash} shows an expression for a while, then the resting one again.
 */
final class Face extends View {
    /** How long left alone before it nods off. */
    private static final long IDLE_MS = 45_000L;
    /** Where the eyes' middle sits on the robot's head (in its widths, up from its screen's bottom). */
    private static final float MID_Y = -0.585f;
    /**
     * How big the eyes are against the circle round them (2.49, the same in the app and the Rates widget, after the
     * user): the robot's head 1.82 times the circle across (its open eyes 68% of it), and how far up or down the robot
     * holds them, three quarters of it (so the highest and lowest fit inside).
     */
    static final float HEAD_TO_CIRCLE = 1.82f, LIFT = 0.75f;

    /** The expressions' eyes (left, right), each n points round its outline (x, y), in the robot's head widths. */
    private static Map<String, float[][]> looks;
    private static int n;

    private static synchronized Map<String, float[][]> looks(Context ctx) {
        if (looks != null) return looks;
        Map<String, float[][]> m = new HashMap<>();
        try (InputStream in = ctx.getAssets().open("eyes.bin")) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            for (int k; (k = in.read(buf)) > 0; ) bo.write(buf, 0, k);
            ByteBuffer b = ByteBuffer.wrap(bo.toByteArray()).order(ByteOrder.LITTLE_ENDIAN);
            b.position(4);
            int count = b.get() & 255;
            n = b.get() & 255;
            for (int e = 0; e < count; e++) {
                byte[] nb = new byte[b.get() & 255];
                b.get(nb);
                float[][] eyes = new float[2][2 * n];
                for (int side = 0; side < 2; side++)
                    for (int k = 0; k < 2 * n; k++) eyes[side][k] = b.getShort() / 10000f;
                m.put(new String(nb, StandardCharsets.UTF_8), eyes);
            }
        } catch (Exception ignored) {
        }
        looks = m;
        return m;
    }

    /**
     * An expression's two eyes drawn on {@code c} (2.49, for the Rates widget's moods), as one shape in {@code paint}:
     * the robot's head {@code head} pixels wide, its eyes' middle at ({@code cx}, {@code cy}), so each expression sits
     * where the robot's does (glee high, sad looking down low), {@code lift} of the way.
     */
    static void drawEyes(Context ctx, Canvas c, String expression, float cx, float cy, float head, float lift, Paint paint) {
        float[][] e = looks(ctx).get(expression);
        if (e == null) return;
        // how far up or down the robot holds them, {@code lift} of it kept (a small ring has less room)
        float mean = 0f;
        for (float[] eye : e) for (int i = 1; i < eye.length; i += 2) mean += eye[i];
        mean /= n * 2;
        cy -= (mean - MID_Y) * (1f - lift) * head;
        Path p = new Path();
        for (float[] eye : e) {
            for (int i = 0; i <= n; i++) {
                int k = (i % n) * 2, k2 = ((i + 1) % n) * 2;
                float mx = cx + (eye[k] + eye[k2]) / 2f * head, my = cy + ((eye[k + 1] + eye[k2 + 1]) / 2f - MID_Y) * head;
                if (i == 0) p.moveTo(mx, my);
                else p.quadTo(cx + eye[k] * head, cy + (eye[k + 1] - MID_Y) * head, mx, my);
            }
            p.close();
        }
        c.drawPath(p, paint);
    }

    /** The app's names for what's happening (from the faces before), as the robot's expressions. */
    private String eyesFor(String name) {
        String e;
        switch (name) {
            case "laugh": case "normal": e = "neutral"; break;
            case "thinking": e = "focused"; break;
            case "approve": case "grateful": e = "happy"; break;
            case "excited": case "love": e = "glee"; break;
            case "poker": e = "unimpressed"; break;
            case "bored": e = "frustrated"; break;
            case "confused": e = "skeptical"; break;
            case "rich": e = "awe"; break;
            case "sad": e = "saddown"; break;
            case "dizzy": e = "scared"; break;
            case "playful": case "kiss": e = "wink"; break;
            case "cool": e = "suspicious"; break;
            default: e = name;
        }
        return looks(getContext()).containsKey(e) ? e : "neutral";
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Random rnd = new Random();
    private final Handler ui = new Handler(Looper.getMainLooper());

    private final float[][] from, to, cur;
    private float blink, lookX, lookY;
    private String curName = "", restName = "neutral";
    private boolean flashing;
    private ValueAnimator morph, blinker, glancer, spinner;

    private final Runnable back = () -> {
        flashing = false;
        show(restName);
    };
    private final Runnable doze = () -> {
        ui.removeCallbacks(back);
        flashing = false;
        show("sleepy");
        ui.postDelayed(this::fallAsleep, 1600);
    };
    private final Runnable blinkLater = new Runnable() {
        @Override public void run() {
            blinkOnce(rnd.nextFloat() < 0.15f);
            ui.postDelayed(this, 2600 + rnd.nextInt(3600));
        }
    };
    private final Runnable glanceLater = new Runnable() {
        @Override public void run() {
            if (!flashing && "neutral".equals(curName)) {
                // mostly back to the middle, now and then a look aside
                boolean aside = rnd.nextFloat() < 0.55f;
                glance(aside ? rnd.nextFloat() * 1.6f - 0.8f : 0f, aside ? rnd.nextFloat() * 0.8f - 0.4f : 0f);
            }
            ui.postDelayed(this, 1500 + rnd.nextInt(2600));
        }
    };

    Face(Context ctx) {
        super(ctx);
        paint.setColor(0xFFF5F4FA);
        paint.setStyle(Paint.Style.FILL);
        looks(ctx);
        from = new float[2][2 * n];
        to = new float[2][2 * n];
        cur = new float[2][2 * n];
        snap(restName);
        setOnClickListener(v -> {
            // a tap: a little play
            String[] fun = {"glee", "wink", "happy", "awe", "surprised"};
            flash(fun[rnd.nextInt(fun.length)], 1600);
        });
        setContentDescription("Face");
    }

    /** The expression it goes back to (shown now unless another is showing for a while). */
    void rest(String name) {
        restName = eyesFor(name);
        if (!flashing && !asleep()) show(restName);
    }

    /** Shows {@code name} for {@code ms}, then the resting expression again. */
    void flash(String name, long ms) {
        touch();
        show(name);
        flashing = true;
        ui.removeCallbacks(back);
        ui.postDelayed(back, ms);
    }

    /** Something was done: it's awake (surprised a moment if it was dozing), and the doze timer starts again. */
    void touch() {
        ui.removeCallbacks(doze);
        ui.postDelayed(doze, IDLE_MS);
        if (asleep()) {
            ui.removeCallbacksAndMessages(null);
            ui.postDelayed(doze, IDLE_MS);
            startIdle();
            show("surprised");
            flashing = true;
            ui.postDelayed(back, 700);
        }
    }

    private boolean asleep() {
        return "sleepy".equals(curName) || "asleep".equals(curName);
    }

    /** Morphs to the expression {@code name} (the app's names, or the robot's own). */
    void show(String name) {
        String e = eyesFor(name);
        stopSpin();
        if ("dizzy".equals(name)) spin();
        // thinking looks up and aside; anything else back to the middle
        if ("thinking".equals(name)) glance(0.7f, -0.7f);
        else if (!"neutral".equals(e) && !"dizzy".equals(name)) glance(0f, 0f);
        if (e.equals(curName) || n == 0) return;
        curName = e;
        float[][] target = looks(getContext()).get(e);
        for (int s = 0; s < 2; s++) {
            System.arraycopy(cur[s], 0, from[s], 0, 2 * n);
            System.arraycopy(target[s], 0, to[s], 0, 2 * n);
        }
        if (morph != null) morph.cancel();
        morph = ValueAnimator.ofFloat(0f, 1f);
        morph.setDuration(220);
        morph.setInterpolator(new DecelerateInterpolator(1.4f));
        morph.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            for (int s = 0; s < 2; s++) for (int i = 0; i < 2 * n; i++) cur[s][i] = from[s][i] + (to[s][i] - from[s][i]) * t;
            invalidate();
        });
        morph.start();
    }

    /** Straight to an expression, with no morph (for pictures of it). */
    void snap(String name) {
        curName = eyesFor(name);
        float[][] target = looks(getContext()).get(curName);
        if (target != null) for (int s = 0; s < 2; s++) {
            System.arraycopy(target[s], 0, cur[s], 0, 2 * n);
            System.arraycopy(target[s], 0, to[s], 0, 2 * n);
        }
        blink = 0f;
        lookX = "thinking".equals(name) ? 0.7f : 0f;
        lookY = "thinking".equals(name) ? -0.7f : 0f;
        invalidate();
    }

    private void fallAsleep() {
        ui.removeCallbacks(blinkLater);
        ui.removeCallbacks(glanceLater);
        glance(0f, 0f);
        show("asleep");
    }

    private void blinkOnce(boolean twice) {
        if (asleep() || n == 0 || height(cur[0]) < 0.06f) return;
        if (blinker != null) blinker.cancel();
        blinker = twice ? ValueAnimator.ofFloat(0f, 1f, 0f, 1f, 0f) : ValueAnimator.ofFloat(0f, 1f, 0f);
        blinker.setDuration(twice ? 360 : 180);
        blinker.addUpdateListener(a -> {
            blink = (float) a.getAnimatedValue();
            invalidate();
        });
        blinker.start();
    }

    /** An eye's height, in the robot's head widths. */
    private static float height(float[] e) {
        float lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
        for (int i = 1; i < e.length; i += 2) {
            lo = Math.min(lo, e[i]);
            hi = Math.max(hi, e[i]);
        }
        return hi - lo;
    }

    private void glance(float x, float y) {
        if (glancer != null) glancer.cancel();
        final float x0 = lookX, y0 = lookY;
        glancer = ValueAnimator.ofFloat(0f, 1f);
        glancer.setDuration(170);
        glancer.setInterpolator(new DecelerateInterpolator());
        glancer.addUpdateListener(a -> {
            float k = (float) a.getAnimatedValue();
            lookX = x0 + (x - x0) * k;
            lookY = y0 + (y - y0) * k;
            invalidate();
        });
        glancer.start();
    }

    /** Dizzy: the eyes roll round and round. */
    private void spin() {
        if (glancer != null) glancer.cancel();
        spinner = ValueAnimator.ofFloat(0f, (float) (Math.PI * 4));
        spinner.setDuration(900);
        spinner.setInterpolator(new LinearInterpolator());
        spinner.addUpdateListener(a -> {
            float ang = (float) a.getAnimatedValue();
            lookX = (float) Math.cos(ang) * 0.7f;
            lookY = (float) Math.sin(ang) * 0.5f;
            invalidate();
        });
        spinner.start();
    }

    private void stopSpin() {
        if (spinner != null) {
            spinner.cancel();
            spinner = null;
        }
    }

    private void startIdle() {
        ui.removeCallbacks(blinkLater);
        ui.removeCallbacks(glanceLater);
        ui.postDelayed(blinkLater, 1800 + rnd.nextInt(2000));
        ui.postDelayed(glanceLater, 1200 + rnd.nextInt(1500));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ui.postDelayed(doze, IDLE_MS);
        startIdle();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ui.removeCallbacksAndMessages(null);
        for (ValueAnimator a : new ValueAnimator[]{morph, blinker, glancer, spinner}) if (a != null) a.cancel();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (n == 0) return;
        float w = getWidth(), h = getHeight(), s = Math.min(w, h) * HEAD_TO_CIRCLE; // the view is the circle
        // the look: the eyes shift a little (in head widths)
        float ox = w / 2f + lookX * 0.045f * s, oy = h / 2f + lookY * 0.035f * s;
        float[][] blinkTo = blink > 0f ? looks.get("blinklow") : null;
        // both eyes one shape, painted once: where they meet (the blink's one line) there's no seam
        path.reset();
        // the robot's up and down, LIFT of it (both eyes' middle, as drawEyes does)
        float mean = 0f;
        for (float[] eye : cur) for (int i = 1; i < 2 * n; i += 2) mean += eye[i];
        oy -= (mean / (2 * n) - MID_Y) * (1f - LIFT) * s;
        for (int side = 0; side < 2; side++) {
            float[] e = cur[side];
            // a blink: both eyes squeeze into the robot's one long line, at their own height
            float cy = 0f, by = 0f;
            if (blinkTo != null) {
                for (int i = 1; i < 2 * n; i += 2) {
                    cy += e[i];
                    by += blinkTo[side][i];
                }
                cy /= n;
                by /= n;
            }
            for (int i = 0; i <= n; i++) {
                int k = (i % n) * 2, k2 = ((i + 1) % n) * 2;
                float x1 = e[k], y1 = e[k + 1], x2 = e[k2], y2 = e[k2 + 1];
                if (blinkTo != null) {
                    float[] b = blinkTo[side];
                    x1 += (b[k] - x1) * blink;
                    y1 += (b[k + 1] - by + cy - y1) * blink;
                    x2 += (b[k2] - x2) * blink;
                    y2 += (b[k2 + 1] - by + cy - y2) * blink;
                }
                // a smooth outline: through the middles of its sides, its points the curves' handles
                float px1 = ox + x1 * s, py1 = oy + (y1 - MID_Y) * s;
                float mx = ox + (x1 + x2) / 2f * s, my = oy + ((y1 + y2) / 2f - MID_Y) * s;
                if (i == 0) path.moveTo(mx, my);
                else path.quadTo(px1, py1, mx, my);
            }
            path.close();
        }
        c.drawPath(path, paint);
    }
}
