package com.fujiapp.remote.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.view.View
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The chosen one of a few, raised: the segmented control's pill (a lighter navy, its top edge catching the light),
 * filling its bounds. Also the chosen tab's ground and an icon's small square.
 */
class RaisedDrawable(context: Context, private val radius: Float) : Drawable() {
    private val px = context.resources.displayMetrics.density
    private val box = RectF()
    private val edge = RectF()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = max(1f, px)
    }

    override fun onBoundsChange(bounds: Rect) {
        box.set(bounds)
        edge.set(box)
        edge.inset(px * 0.5f, px * 0.5f)
        p.shader = LinearGradient(0f, box.top, 0f, box.bottom, PILL_TOP, PILL_BOTTOM, Shader.TileMode.CLAMP)
        line.shader = LinearGradient(
            0f, box.top, 0f, box.top + box.height() * 0.5f,
            intArrayOf(Scene.alpha(Nova.ICE, 0.2f), Scene.alpha(Nova.ICE, 0.05f), 0), floatArrayOf(0f, 0.4f, 1f), Shader.TileMode.CLAMP,
        )
    }

    override fun draw(canvas: Canvas) {
        if (box.isEmpty) return
        val r = min(radius, box.height() / 2)
        canvas.drawRoundRect(box, r, r, p)
        canvas.drawRoundRect(edge, r, r, line)
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    companion object {
        /** The track a raised pill sits in, and the pill, top to bottom (Worldly's segmented control). */
        const val TRACK = 0xFF10131A.toInt()
        const val PILL_TOP = 0xFF2C313B.toInt()
        const val PILL_BOTTOM = 0xFF22262E.toInt()
    }
}

/**
 * Frosted glass that floats over the page (a notice, a "Saving…" tag): a translucent dark grey with a faint sheen
 * along its top, the frost every card has, and a glass rim brightest at the top left ([Theme.glassEdge]), never fading
 * as far as a button's. As [GlassBar] draws itself when it floats, without the blur of what's behind.
 */
class BarDrawable(context: Context, private val radius: Float) : Drawable() {
    private val px = context.resources.displayMetrics.density
    private val box = RectF()
    private val edge = RectF()
    private val path = android.graphics.Path()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
    private val sheen = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = max(1f, 1.2f * px)
    }

    override fun onBoundsChange(bounds: Rect) {
        box.set(bounds)
        val r = min(radius, box.height() / 2)
        roundedPath(path, box, r)
        val inset = rim.strokeWidth / 2
        edge.set(box)
        edge.inset(inset, inset)
        p.color = Scene.alpha(0xFF14171E.toInt(), 0.94f)
        sheen.shader = LinearGradient(0f, box.top, 0f, box.top + box.height() * 0.6f, 0x14FFFFFF, 0, Shader.TileMode.CLAMP)
        rim.shader = Theme.glassEdge(box, Nova.ICE, RIM)
    }

    override fun draw(canvas: Canvas) {
        if (box.isEmpty) return
        val r = min(radius, box.height() / 2)
        canvas.withClip(path) {
            drawRect(box, p)
            drawRect(box, sheen)
            Stage.grain(this, box)
        }
        canvas.drawRoundRect(edge, max(0f, r - rim.strokeWidth / 2), max(0f, r - rim.strokeWidth / 2), rim)
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    private companion object {
        /** How strong its rim is along its length, as the floating bar's. */
        val RIM = floatArrayOf(0.55f, 0.46f, 0.3f, 0.24f, 0.28f, 0.36f, 0.4f)
    }
}

/**
 * A status lamp: a small dot of its colour, its middle hotter (as every light in Nova: the colour mixed towards white),
 * and a faint bloom round it. Green when fine, amber when it needs a look, the light while something's live.
 */
class LedDrawable(var color: Int) : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var shown = 0

    override fun draw(canvas: Canvas) {
        val b = bounds
        val r = min(b.width(), b.height()) / 2f
        if (r <= 0f) return
        if (shown != color || p.shader == null) {
            shown = color
            val rgb = color and 0x00FFFFFF
            p.shader = RadialGradient(
                b.exactCenterX(), b.exactCenterY(), r,
                intArrayOf(Scene.hotOf(color), color, color, (0x47 shl 24) or rgb, (0x12 shl 24) or rgb, rgb),
                floatArrayOf(0f, 0.12f, 0.26f, 0.31f, 0.6f, 1f), Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(b.exactCenterX(), b.exactCenterY(), r, p)
    }

    override fun onBoundsChange(bounds: Rect) {
        p.shader = null
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/**
 * The shutter: the page's main action, so solid in the light. A disc of ice crystal (the light a touch paler towards
 * the top left, deeper at the bottom right) with a glass rim, inside a thin ring of crystal, filling its bounds.
 * Pressed, the disc is 14% darker; busy, the caller fades it.
 */
class ShutterDrawable(context: Context, private val pressed: Boolean = false) : Drawable() {
    private val d = context.resources.displayMetrics.density
    private var picture: Bitmap? = null

    override fun onBoundsChange(bounds: Rect) {
        picture = null
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return
        val pic = picture ?: createBitmap(b.width(), b.height()).also { bmp ->
            val c = Canvas(bmp)
            val cx = b.width() / 2f
            val cy = b.height() / 2f
            // The ring's outer edge is the view's edge, so the shutter lines up with what's beside it.
            val stroke = 2.2f * d
            val outer = min(cx, cy) - stroke / 2
            val ringBox = RectF(cx - outer, cy - outer, cx + outer, cy + outer)
            c.drawOval(ringBox, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                color = Scene.alpha(Nova.KEY, 0.42f)
            })
            c.drawOval(ringBox, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                shader = Theme.glassEdge(ringBox, Nova.ICE, Theme.LIT_RIM)
            })
            val disc = outer * 0.8f
            val discBox = RectF(cx - disc, cy - disc, cx + disc, cy + disc)
            val fill = if (pressed) Scene.mix(Nova.KEY, 0xFF000000.toInt(), 0.14f) else Nova.KEY
            c.drawOval(discBox, Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply { shader = Theme.crystal(discBox, fill) })
            val rimW = max(1f, 1.4f * d)
            discBox.inset(rimW / 2, rimW / 2)
            c.drawOval(discBox, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = rimW
                shader = Theme.glassEdge(discBox, Scene.mix(Nova.KEY, 0xFFFFF8EE.toInt(), 0.6f), Theme.LIT_RIM)
            })
            picture = bmp
        }
        canvas.drawBitmap(pic, b.left.toFloat(), b.top.toFloat(), null)
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/**
 * An on/off switch: a recessed capsule with a raised knob. Off, the knob is the segmented control's pill at the start;
 * on, the track is lit (solid in the light, with its glass rim) and the knob white at the end. It fills its bounds.
 */
@SuppressLint("ViewConstructor") // made in code only
class GlassSwitch(c: Context) : View(c) {
    private val d = c.resources.displayMetrics.density
    private val track = RectF()
    private val knob = RectF()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
    private val lit: Drawable = Theme.lit(c, 100f, false)

    var checked = false
        set(value) {
            field = value
            invalidate()
        }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension((48 * d).roundToInt(), (28 * d).roundToInt())
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        track.set(0f, 0f, w.toFloat(), h.toFloat())
        lit.setBounds(0, 0, w, h)
    }

    override fun onDraw(canvas: Canvas) {
        val r = track.height() / 2
        if (checked) {
            lit.draw(canvas)
        } else {
            p.shader = null
            p.style = Paint.Style.FILL
            p.color = RaisedDrawable.TRACK
            canvas.drawRoundRect(track, r, r, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = max(1f, 0.8f * d)
            p.color = Scene.alpha(Nova.ICE, 0.1f)
            canvas.drawRoundRect(track, r, r, p)
        }
        val kr = r - 3 * d
        val kx = if (checked) track.right - r else track.left + r
        knob.set(kx - kr, track.centerY() - kr, kx + kr, track.centerY() + kr)
        p.style = Paint.Style.FILL
        p.shader = if (checked) {
            LinearGradient(0f, knob.top, 0f, knob.bottom, 0xFFFFFFFF.toInt(), Nova.ON, Shader.TileMode.CLAMP)
        } else {
            LinearGradient(0f, knob.top, 0f, knob.bottom, 0xFF3A404C.toInt(), RaisedDrawable.PILL_BOTTOM, Shader.TileMode.CLAMP)
        }
        canvas.drawOval(knob, p)
        if (!checked) {
            p.shader = Theme.glassEdge(knob, Nova.ICE, Theme.DARK_RIM)
            p.style = Paint.Style.STROKE
            p.strokeWidth = max(1f, d)
            canvas.drawOval(knob, p)
        }
        p.shader = null
    }
}

/**
 * A ring of lamps, like a lighting rig seen head on: [COUNT] lamps over 270°, lit up to [fraction] in the light
 * (Worldly's ice), hotter towards the end of the run; the rest faint crystal.
 */
@SuppressLint("ViewConstructor") // made in code only
class LedRing(c: Context) : View(c) {
    private val d = c.resources.displayMetrics.density
    private val lamp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    var fraction: Float? = null
        set(value) {
            field = value
            invalidate()
        }

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null) // for the glow
        lamp.strokeWidth = 3.2f * d
        halo.strokeWidth = 5f * d
        halo.maskFilter = BlurMaskFilter(5 * d, BlurMaskFilter.Blur.NORMAL)
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val outer = min(cx, cy) - 8 * d
        val inner = outer - 14 * d
        val lit = ((fraction ?: 0f).coerceIn(0f, 1f) * COUNT).roundToInt()
        for (k in 0 until COUNT) {
            val a = Math.toRadians(-225.0 + k * 270.0 / (COUNT - 1))
            val x1 = cx + inner * cos(a).toFloat()
            val y1 = cy + inner * sin(a).toFloat()
            val x2 = cx + outer * cos(a).toFloat()
            val y2 = cy + outer * sin(a).toFloat()
            if (k < lit) {
                val t = k / max(1f, lit - 1f)
                halo.color = Scene.alpha(Nova.KEY, 0.3f + 0.25f * t)
                canvas.drawLine(x1, y1, x2, y2, halo)
                lamp.color = Scene.mix(Scene.mix(Nova.KEY_DEEP, Nova.KEY, 0.7f), Nova.KEY_HOT, t * 0.75f)
            } else {
                lamp.color = Scene.alpha(Nova.ICE, 0.09f)
            }
            canvas.drawLine(x1, y1, x2, y2, lamp)
        }
    }

    private companion object {
        const val COUNT = 60
    }
}

/** A rectangle with rounded corners of [radius] (reduced to fit). */
fun roundedPath(path: android.graphics.Path, r: RectF, radius: Float) {
    path.reset()
    if (r.width() <= 0f || r.height() <= 0f) return
    val rad = min(radius, min(r.width(), r.height()) / 2).coerceAtLeast(0f)
    path.addRoundRect(r, rad, rad, android.graphics.Path.Direction.CW)
}

/**
 * A plain rounded box: a fill and an optional hairline (Nova.box), for small solid shapes. It can be copied
 * ([getConstantState]): Material's slider copies the thumb it's given, and a drawable that can't be copied crashes it.
 */
class RoundedDrawable(private val fill: Int, private val stroke: Int, private val strokeWidth: Float, private val radius: Float) : Drawable() {
    private val state = object : ConstantState() {
        override fun newDrawable(): Drawable = RoundedDrawable(fill, stroke, strokeWidth, radius)
        override fun getChangingConfigurations(): Int = 0
    }

    override fun getConstantState(): ConstantState = state

    private val path = android.graphics.Path()
    private val edge = android.graphics.Path()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onBoundsChange(bounds: Rect) {
        val r = RectF(bounds)
        roundedPath(path, r, radius)
        val h = strokeWidth / 2
        roundedPath(edge, RectF(r.left + h, r.top + h, r.right - h, r.bottom - h), max(0f, radius - h))
    }

    override fun draw(canvas: Canvas) {
        if (fill ushr 24 != 0) {
            p.style = Paint.Style.FILL
            p.color = fill
            canvas.drawPath(path, p)
        }
        if (stroke ushr 24 != 0 && strokeWidth > 0f) {
            p.style = Paint.Style.STROKE
            p.strokeWidth = strokeWidth
            p.color = stroke
            canvas.drawPath(edge, p)
        }
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/** A frame whose children are clipped to rounded corners, on a ground colour (pictures set into glass). */
@SuppressLint("ViewConstructor") // made in code only
class RoundedFrame(c: Context, private val radius: Float, ground: Int = 0xFF000000.toInt()) : android.widget.FrameLayout(c) {
    private val clip = android.graphics.Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ground }

    init {
        setWillNotDraw(false)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        roundedPath(clip, RectF(0f, 0f, w.toFloat(), h.toFloat()), radius)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawPath(clip, paint)
    }

    override fun dispatchDraw(canvas: Canvas) {
        canvas.withClip(clip) { super.dispatchDraw(this) }
    }
}
