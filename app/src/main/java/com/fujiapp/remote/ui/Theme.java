package com.fujiapp.remote.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.widget.TextView;

/**
 * The look: Nova, Worldly's visual language (see the Nova_Visuals repository). A black room; cards of deep navy glass
 * that read by their edges, an icy rim brightest at the top left ({@link Stage}); one light, Worldly's ice at rest
 * ({@link Scene#idle}), for what's on and what's live; figures in polished silver ({@link Chrome}); labels in bold
 * spaced capitals and everything you read in sentence case; a segmented control for a few choices ({@code Kit.Segmented})
 * and a frosted tab bar ({@link GlassBar}). Green means fine and amber means "needs a look", always with words; nothing
 * else is coloured. Type is Futura 100: Text Medium for reading, Bold for labels and titles.
 */
final class Theme {
    private Theme() {}

    // surfaces
    static final int BG = 0xFF000000;        // the room behind everything: black, all over
    /** A card: nearly the panels' black, so the room behind barely shows. */
    static final int CARD = 0xF5010203;
    // text
    static final int TEXT = 0xFFEEF4F8;
    static final int TEXT_SOFT = 0xFFC9D4DD;
    static final int MUTED = 0xFF8FA0B3;
    static final int DIM = 0xFF6F8091;
    /** Chosen and not chosen (the segmented control's, the tab bar's). */
    static final int ON = 0xFFF4F7FA, OFF = 0xFF7D8899;
    /** Ink on the light pill and on lit things. */
    static final int INK = 0xFF0B0D12;
    // signals: amber only for "needs a look", green for "fine"
    static final int AMBER = 0xFFEB9438;
    static final int GREEN = 0xFF34D399;

    private static final Scene LIGHT = Scene.idle();

    /** The one light everything is drawn in: Worldly's ice, at rest (Fuji Remote plays nothing). */
    static Scene accent() {
        return LIGHT;
    }

    /** The light's main colour (#8FCBFF), for what's on, live or stands out from fair. */
    static int key() {
        return LIGHT.key;
    }

    /** A hairline between rows: ice, 7%. */
    static int hairline() {
        return Scene.alpha(Stage.ICE, 0.07f);
    }

    private static Typeface uiMedium, uiSemi, uiBold, monoMedium, monoSemi, monoBold;

    /**
     * How large text is drawn for a given size. Every size was tuned for Carbon+, the font before Futura, whose capitals
     * are 0.58 of its size; Futura's are 0.754, so sizes are scaled by this to keep the same capital height.
     */
    static final float FONT_SCALE = 0.58f / 0.754f;

    private static synchronized void init(Context c) {
        if (uiMedium != null) return;
        Context app = c.getApplicationContext();
        // Futura 100 everywhere: Text Medium (cut for small sizes) for text and numbers, Bold for titles and labels.
        Typeface regular = load(app, "fonts/futura100-text-medium.otf", Typeface.create("sans-serif-medium", Typeface.NORMAL));
        Typeface bold = load(app, "fonts/futura100-bold.otf", Typeface.create("sans-serif", Typeface.BOLD));
        uiMedium = regular;
        uiSemi = regular;
        uiBold = bold;
        monoMedium = regular;
        monoSemi = regular;
        monoBold = bold;
    }

    private static Typeface load(Context c, String asset, Typeface fallback) {
        try {
            return Typeface.createFromAsset(c.getAssets(), asset);
        } catch (Exception e) {
            return fallback;
        }
    }

    static Typeface uiMedium(Context c) { init(c); return uiMedium; }
    static Typeface uiSemi(Context c) { init(c); return uiSemi; }
    static Typeface uiBold(Context c) { init(c); return uiBold; }
    static Typeface monoMedium(Context c) { init(c); return monoMedium; }
    static Typeface monoSemi(Context c) { init(c); return monoSemi; }
    static Typeface monoBold(Context c) { init(c); return monoBold; }

    // ---- drawables ----

    static float dp(Context c, float v) { return v * c.getResources().getDisplayMetrics().density; }

    /** A plain rounded box with an optional 1 dp border (stroke = 0 for none). */
    static GradientDrawable box(Context c, int fill, int stroke, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        if (stroke != 0) g.setStroke(Math.max(1, Math.round(dp(c, 1))), stroke);
        return g;
    }

    /** A card: deep navy glass with a sheen, a frost and an icy rim brightest at the top left ({@link Stage}). */
    static Drawable card(Context c, float radiusDp) {
        return new Card(dp(c, radiusDp), dp(c, 1), CARD);
    }

    /** How strong the glass ring round the page's face is along its length ({@link #glassEdge}). */
    private static final float[] RING_RIM = {0.75f, 0.55f, 0.28f, 0.2f, 0.26f, 0.42f, 0.5f};

    /** A ring of crystal round something round: the face in the page's head. */
    static Drawable ring(Context c) {
        return new GlassButton(0x00000000, 0, dp(c, 1.3f), Stage.ICE, RING_RIM, true);
    }

    /** An icon disc: dark glass, a faint icy line round it (the face sits in one). */
    static Drawable disc(Context c) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Scene.mix(0xFF1E222A, Stage.ICE, 0.07f), Scene.mix(0xFF1E222A, 0xFF000000, 0.14f)});
        g.setShape(GradientDrawable.OVAL);
        g.setStroke(Math.max(1, Math.round(dp(c, 0.8f))), Scene.alpha(Stage.ICE, 0.12f));
        return g;
    }

    /** A pill: fully round ends, {@code fill}, and a faint icy line round it when {@code edged}. */
    static GradientDrawable pill(Context c, int fill, boolean edged) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, 100));
        if (edged) g.setStroke(Math.max(1, Math.round(dp(c, 0.8f))), Scene.alpha(Stage.ICE, 0.12f));
        return g;
    }

    /** A small tag: a pill washed in {@code colour}, its line a little stronger. */
    static GradientDrawable tag(Context c, int colour) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(Scene.alpha(colour, 0.1f));
        g.setCornerRadius(dp(c, 100));
        g.setStroke(Math.max(1, Math.round(dp(c, 0.8f))), Scene.alpha(colour, 0.34f));
        return g;
    }

    /**
     * A well inside a card (inputs): the crystal's navy glass with an icy hairline; it takes the light while typing:
     * key 18% to 10%, a key 60% edge.
     */
    static GradientDrawable well(Context c, float radiusDp, boolean active) {
        Scene s = accent();
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, active
                ? new int[]{Scene.alpha(s.key, 0.18f), Scene.alpha(s.key, 0.1f)}
                : new int[]{0xFF111520, 0xFF080A10});
        g.setCornerRadius(dp(c, radiusDp));
        g.setStroke(Math.max(1, Math.round(dp(c, 1))), active ? Scene.alpha(s.key, 0.6f) : Scene.alpha(Stage.ICE, 0.16f));
        return g;
    }

    /** A card picture ({@link #card}), drawn once whenever its size changes. */
    static final class Card extends Drawable {
        private final float radius, px;
        private final int fill;
        private final Scene scene = accent();
        private Bitmap picture;

        Card(float radius, float px, int fill) {
            this.radius = radius;
            this.px = px;
            this.fill = fill;
        }

        @Override
        protected void onBoundsChange(Rect b) {
            picture = null;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            if (picture == null) {
                picture = Bitmap.createBitmap(b.width(), b.height(), Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(picture);
                float r = Math.min(radius, b.height() / 2f), opacity = ((fill >>> 24) & 0xFF) / 255f;
                RectF box = new RectF(0, 0, b.width(), b.height());
                Stage.fill(c, box, Stage.round(r), scene, opacity, px, 0f, null);
                c.restore();
                Stage.rim(c, box, Stage.round(r), px);
            }
            canvas.drawBitmap(picture, b.left, b.top, null);
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter cf) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /**
     * Something that's on, or the main action: solid in the light's main colour, with a glass rim paler than it
     * ({@link #glassEdge}); its text near black.
     */
    static Drawable lit(Context c, float radiusDp, boolean pressed) {
        Scene s = accent();
        int fill = s.key;
        return new GlassButton(pressed ? Scene.mix(fill, 0xFF000000, 0.14f) : fill, dp(c, radiusDp), dp(c, 1.2f),
                Scene.mix(fill, 0xFFFFF8EE, 0.6f), LIT_RIM, false);
    }

    /** A dark button's fill: the crystal's deep navy glass, with a breath of the light. */
    static int darkFill() {
        return Scene.mix(0xFF141823, accent().key, 0.04f);
    }

    /** A dark button's rim colour: the crystal's icy white, a touch of the light's line colour in it. */
    static int darkEdge() {
        return Scene.mix(Stage.ICE, accent().line, 0.1f);
    }

    /**
     * A button's fill as crystal: its colour a touch lighter towards the top left, where the light is, and a touch
     * deeper towards the bottom right, across {@code box}.
     */
    static android.graphics.Shader crystal(RectF box, int fill) {
        return new android.graphics.LinearGradient(box.left, box.top, box.right, box.bottom,
                Scene.mix(fill, Stage.ICE, 0.07f), Scene.mix(fill, 0xFF000000, 0.14f), android.graphics.Shader.TileMode.CLAMP);
    }

    private static float[] scaled(float[] a, float k) {
        float[] out = new float[a.length];
        for (int i = 0; i < a.length; i++) out[i] = a[i] * k;
        return out;
    }

    /** How strong a glass rim is along its length ({@link #glassEdge}): a dark button's, and a lit one's, fuller. */
    static final float[] DARK_RIM = {0.27f, 0.2f, 0.06f, 0.03f, 0.06f, 0.13f, 0.15f};
    static final float[] LIT_RIM = {0.8f, 0.66f, 0.36f, 0.28f, 0.34f, 0.5f, 0.56f};
    /** Where along the rim each strength is, from its top left (0) round to its bottom right (1). */
    private static final float[] RIM_AT = {0f, 0.2f, 0.35f, 0.5f, 0.65f, 0.8f, 1f};

    /**
     * A glass rim's colour along its length: light caught by the glass's edge, brightest at the top left, fading almost
     * to nothing across the middle and coming back, softer, at the bottom right. A gradient at 45° across {@code box},
     * in {@code colour}, {@code alphas} strong at {@link #RIM_AT}.
     */
    static android.graphics.Shader glassEdge(RectF box, int colour, float[] alphas) {
        float cx = box.centerX(), cy = box.centerY(), q = (box.width() + box.height()) / 4f;
        int[] colours = new int[alphas.length];
        for (int i = 0; i < alphas.length; i++) colours[i] = Scene.alpha(colour, alphas[i]);
        return new android.graphics.LinearGradient(cx - q, cy - q, cx + q, cy + q, colours, RIM_AT,
                android.graphics.Shader.TileMode.CLAMP);
    }

    /** A button: a solid fill in its rounded shape (or round), with a glass rim ({@link #glassEdge}). */
    private static final class GlassButton extends Drawable {
        private final int fill, edge;
        private final float radius, stroke;
        private final float[] rim;
        private final boolean round;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        private final RectF box = new RectF();

        GlassButton(int fill, float radius, float stroke, int edge, float[] rim, boolean round) {
            this.fill = fill;
            this.radius = radius;
            this.stroke = Math.max(1f, stroke);
            this.edge = edge;
            this.rim = rim;
            this.round = round;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            box.set(b);
            float r = round ? Math.min(b.width(), b.height()) / 2f : Math.min(radius, b.height() / 2f);
            if ((fill >>> 24) != 0) { // a ring has no fill: only its rim over what's under it
                paint.setStyle(Paint.Style.FILL);
                paint.setShader(crystal(box, fill));
                canvas.drawRoundRect(box, r, r, paint);
            }
            float in = stroke / 2;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setShader(glassEdge(box, edge, rim));
            box.inset(in, in);
            canvas.drawRoundRect(box, r - in, r - in, paint);
            // the bevel's inner line, fainter
            float deep = stroke * 1.8f;
            paint.setStrokeWidth(Math.max(1f, stroke * 0.6f));
            paint.setShader(glassEdge(box, edge, scaled(rim, 0.35f)));
            box.inset(deep, deep);
            canvas.drawRoundRect(box, Math.max(0, r - in - deep), Math.max(0, r - in - deep), paint);
            paint.setShader(null);
        }

        @Override
        public void getOutline(android.graphics.Outline outline) {
            Rect b = getBounds();
            float r = round ? Math.min(b.width(), b.height()) / 2f : Math.min(radius, b.height() / 2f);
            outline.setRoundRect(b, r);
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter cf) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** A button that's off, or a quieter action: navy glass with an icy rim. */
    static Drawable dark(Context c, float radiusDp, boolean pressed) {
        int fill = darkFill();
        return new GlassButton(pressed ? Scene.mix(fill, 0xFFFFFFFF, 0.06f) : fill, dp(c, radiusDp), dp(c, 1.2f),
                darkEdge(), DARK_RIM, false);
    }

    /** A round button for an icon alone (44): navy glass with an icy rim, as {@link #dark}. */
    static Drawable darkRound(Context c, boolean pressed) {
        int fill = darkFill();
        return new GlassButton(pressed ? Scene.mix(fill, 0xFFFFFFFF, 0.06f) : fill, 0, dp(c, 1.2f), darkEdge(), DARK_RIM,
                true);
    }

    /** A TextView with the subtle colour fringe all text has (none in the chosen look), its size set for Futura. */
    static class FringeText extends TextView {
        /** Sizes as tuned for Carbon+, drawn at the same capital height in Futura ({@link #FONT_SCALE}). */
        @Override
        public void setTextSize(int unit, float size) {
            super.setTextSize(unit, size * FONT_SCALE);
        }

        FringeText(Context c) {
            super(c);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Lens.text(this, canvas);
            super.onDraw(canvas);
        }
    }

    /**
     * Big numbers in polished metal: white at the top of the figures turning to a cool silver at their foot. No
     * fringe, no glow.
     */
    static class Chrome extends TextView {
        Chrome(Context c) {
            super(c);
        }

        @Override
        public void setTextSize(int unit, float size) {
            super.setTextSize(unit, size * FONT_SCALE);
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            Paint.FontMetrics fm = getPaint().getFontMetrics();
            float base = getBaseline(), top = base + fm.ascent * 0.78f;
            getPaint().setShader(new android.graphics.LinearGradient(0, top, 0, base,
                    new int[]{0xFFFFFFFF, 0xFFE6EAF0, 0xFFA3ACB8}, new float[]{0f, 0.42f, 1f},
                    android.graphics.Shader.TileMode.CLAMP));
        }
    }

    /** An input with the subtle colour fringe all text has, as {@link FringeText}. */
    static class FringeEdit extends android.widget.EditText {
        @Override
        public void setTextSize(int unit, float size) {
            super.setTextSize(unit, size * FONT_SCALE);
        }

        FringeEdit(Context c) {
            super(c);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Lens.text(this, canvas);
            super.onDraw(canvas);
        }
    }

    /** Small label: bold capitals, spaced out, like markings on a piece of equipment. */
    static void label(Context c, TextView t) {
        t.setAllCaps(true);
        t.setTypeface(uiBold(c));
        t.setTextSize(11);
        t.setLetterSpacing(0.2f);
    }

    static StateListDrawable pressable(Drawable normal, Drawable pressed) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, pressed);
        s.addState(new int[]{}, normal);
        return s;
    }
}
