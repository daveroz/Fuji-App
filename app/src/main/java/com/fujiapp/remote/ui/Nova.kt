package com.fujiapp.remote.ui

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.StateListDrawable
import android.util.TypedValue
import android.widget.TextView
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Nova, Worldly's visual language (see the Nova_Visuals repository), as LotoLab, SAB Monitor and the Deco launcher
 * wear it: a black room; cards of deep navy glass that read by their edges, an icy rim brightest at the top left; one
 * light, Worldly's ice at rest, for what's on and what's live; labels in bold spaced capitals and everything you read
 * in sentence case. Green means fine and amber means "needs a look", always with words; nothing else is coloured.
 *
 * The drawing is Worldly's own ([Theme], [Stage], [Scene], [Optics], [GlassBar], [Face], ported from LotoLab); this
 * object is the app's way in. Type is Futura 100 (`assets/fonts/`): Text Medium for reading, Bold for labels and
 * titles. Sizes are given as they were tuned for Carbon+, the font before, and drawn at the same capital height
 * ([FONT_SCALE]).
 */
object Nova {
    // surfaces
    const val BG = 0xFF000000.toInt()
    /** What a picture sits on until it loads: the segmented track's navy. */
    const val SURFACE = 0xFF10131A.toInt()
    /** The crystal's icy white: every rim and hairline is drawn in it. */
    const val ICE = 0xFFE2EEFF.toInt()
    // hairlines: ice, faint (7% between rows)
    const val BORDER_SOFT = 0x12E2EEFF
    const val BORDER = 0x1CE2EEFF
    const val BORDER_STRONG = 0x33E2EEFF
    // text
    const val TEXT = 0xFFEEF4F8.toInt()
    const val TEXT_SOFT = 0xFFC9D4DD.toInt()
    const val MUTED = 0xFF8FA0B3.toInt()
    const val DIM = 0xFF6F8091.toInt()
    /** Chosen and not chosen: segments, tabs. */
    const val ON = 0xFFF4F7FA.toInt()
    const val OFF = 0xFF7D8899.toInt()
    /** Ink on lit things. */
    const val INK = 0xFF0B0D12.toInt()
    // the one light: Worldly's ice at rest (Scene.idle), for what's on and what's live
    const val KEY = 0xFF8FCBFF.toInt()
    const val KEY_DEEP = 0xFF2F7FE8.toInt()
    const val KEY_HOT = 0xFFE9F6FF.toInt()
    // signals, always with words
    const val AMBER = 0xFFEB9438.toInt()
    const val GREEN = 0xFF34D399.toInt()

    /**
     * How large text is drawn for a given size: sizes were tuned for Carbon+, whose capitals are 0.58 of its size;
     * Futura's are 0.754.
     */
    const val FONT_SCALE = 0.58f / 0.754f

    /** A control's corner (buttons, wells), and a card's. */
    const val CONTROL_RADIUS = 12f
    const val CARD_RADIUS = 22f

    fun regular(c: Context): Typeface = Theme.uiMedium(c)
    fun bold(c: Context): Typeface = Theme.uiBold(c)

    fun dp(c: Context, v: Float): Float = v * c.resources.displayMetrics.density
    fun dpi(c: Context, v: Int): Int = Math.round(dp(c, v.toFloat()))

    /** A text size as tuned for Carbon+, in Futura (sp). */
    fun sp(v: Float): Float = v * FONT_SCALE

    /** Text that shrinks to fit, between sizes tuned for Carbon+ ([sp]). */
    fun autoSize(t: TextView, minSp: Int, maxSp: Int) {
        val m = t.resources.displayMetrics
        fun px(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp(v.toFloat()), m).roundToInt()
        t.setAutoSizeTextTypeUniformWithConfiguration(px(minSp), max(px(minSp) + 1, px(maxSp)), 1, TypedValue.COMPLEX_UNIT_PX)
    }

    /** A rounded box with an optional 1 dp border (stroke = 0 for none). */
    fun box(c: Context, fill: Int, stroke: Int, radiusDp: Float): Drawable =
        RoundedDrawable(fill, stroke, if (stroke != 0) max(1f, dp(c, 1f)) else 0f, dp(c, radiusDp))

    /** What a piece of glass is: a card, a raised pill on a track, a recessed well, or the frosted bar that floats. */
    enum class Tone { CARD, RAISED, WELL, BAR }

    /**
     * Glass ([Tone]): a card is deep navy glass with a sheen, a frost and an icy rim brightest at the top left;
     * pressed, it's 6% lighter. A well, [pressed], takes the light (an input while typing). [radiusDp] < 0 takes a
     * control's corner.
     */
    fun glass(c: Context, radiusDp: Float, tone: Tone = Tone.CARD, pressed: Boolean = false): Drawable {
        val r = if (radiusDp < 0) CONTROL_RADIUS else radiusDp
        return when (tone) {
            Tone.CARD -> if (pressed) LayerDrawable(arrayOf(Theme.card(c, r), box(c, 0x0FFFFFFF, 0, r))) else Theme.card(c, r)
            Tone.RAISED -> RaisedDrawable(c, dp(c, r))
            Tone.WELL -> Theme.well(c, r, pressed)
            Tone.BAR -> BarDrawable(c, dp(c, r))
        }
    }

    /** Glass that answers a touch: 6% lighter while pressed. */
    fun glassPressable(c: Context, radiusDp: Float, tone: Tone = Tone.CARD): Drawable =
        pressable(glass(c, radiusDp, tone), glass(c, radiusDp, tone, pressed = true))

    /** A quieter action: navy glass with an icy rim, 6% lighter pressed. [radiusDp] < 0 takes a control's corner. */
    fun dark(c: Context, radiusDp: Float): Drawable {
        val r = if (radiusDp < 0) CONTROL_RADIUS else radiusDp
        return pressable(Theme.dark(c, r, false), Theme.dark(c, r, true))
    }

    /** A round button for an icon alone (44): dark glass; pressed, 6% lighter. */
    fun bubble(c: Context, pressed: Boolean = false): Drawable = Theme.darkRound(c, pressed)

    /** The main action: solid in the light, a glass rim paler than it; 14% darker pressed. Text on it is [INK]. */
    fun key(c: Context, radiusDp: Float): Drawable {
        val r = if (radiusDp < 0) CONTROL_RADIUS else radiusDp
        return pressable(Theme.lit(c, r, false), Theme.lit(c, r, true))
    }

    /** Something that's on: solid in the light, filling its bounds, so it's the same size as what's beside it. */
    fun lit(c: Context, radiusDp: Float, pressed: Boolean = false): Drawable = Theme.lit(c, radiusDp, pressed)

    /** The disc the face sits in, and the ring of crystal round it. */
    fun disc(c: Context): Drawable = Theme.disc(c)
    fun ring(c: Context): Drawable = Theme.ring(c)

    /** A status lamp with its glow: give the view about three times the lamp's size. */
    fun led(color: Int): Drawable = LedDrawable(color)

    fun pressable(normal: Drawable, pressed: Drawable): StateListDrawable = StateListDrawable().apply {
        addState(intArrayOf(android.R.attr.state_pressed), pressed)
        addState(intArrayOf(), normal)
    }

    /** Small label: bold capitals, spaced out, like markings on a piece of equipment. */
    fun label(c: Context, t: TextView, sizeSp: Float = 11f, color: Int = MUTED) {
        t.isAllCaps = true
        t.typeface = bold(c)
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp(sizeSp))
        t.letterSpacing = 0.2f
        t.setTextColor(color)
    }
}
