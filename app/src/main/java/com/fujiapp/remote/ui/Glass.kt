package com.fujiapp.remote.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.view.View
import androidx.core.graphics.withClip
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The lit frame over the chosen one of a few: #B2B2B2, 1 px, over a 6% white fill, filling its bounds, square. Also
 * the chosen chip's ground. (Until 3.0 a raised navy pill; the name stays.)
 */
class RaisedDrawable(context: Context, @Suppress("unused") private val radius: Float) : Drawable() {
    private val px = context.resources.displayMetrics.density
    private val box = RectF()
    private val edge = RectF()
    private val p = Paint().apply { color = LIT }
    private val line = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = max(1f, Math.round(px).toFloat())
        color = FRAME
    }

    override fun onBoundsChange(bounds: Rect) {
        box.set(bounds)
        edge.set(box)
        edge.inset(line.strokeWidth / 2, line.strokeWidth / 2)
    }

    override fun draw(canvas: Canvas) {
        if (box.isEmpty) return
        canvas.drawRect(box, p)
        canvas.drawRect(edge, line)
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    companion object {
        /** A switch's cells, black to grey, and the lit frame's line and fill. */
        const val TRACK = 0xFF141414.toInt()
        const val PILL_TOP = 0xFF1F1F1F.toInt()
        const val PILL_BOTTOM = 0xFF1F1F1F.toInt()
        const val FRAME = 0xFFB2B2B2.toInt()
        const val LIT = 0x0FFFFFFF
    }
}

/**
 * A bar that floats over the page (a notice, a "Saving…" tag): #111, square, a 1 px #333 line round it. (Until 3.0
 * frosted glass.)
 */
class BarDrawable(context: Context, @Suppress("unused") private val radius: Float) : Drawable() {
    private val px = context.resources.displayMetrics.density
    private val box = RectF()
    private val edge = RectF()
    private val p = Paint().apply { color = Nova.CARD }
    private val rim = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = max(1f, Math.round(px).toFloat())
        color = Nova.BORDER
    }

    override fun onBoundsChange(bounds: Rect) {
        box.set(bounds)
        edge.set(box)
        edge.inset(rim.strokeWidth / 2, rim.strokeWidth / 2)
    }

    override fun draw(canvas: Canvas) {
        if (box.isEmpty) return
        canvas.drawRect(box, p)
        canvas.drawRect(edge, rim)
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/**
 * A status dot: a small square of its colour, a third of its bounds, centred, no glow. Sage when fine, clay when it
 * needs a look or while something's live, #737373 when off.
 */
class LedDrawable(var color: Int) : Drawable() {
    private val p = Paint()

    override fun draw(canvas: Canvas) {
        val b = bounds
        val r = min(b.width(), b.height()) / 6f
        if (r <= 0f) return
        p.color = color
        canvas.drawRect(b.exactCenterX() - r, b.exactCenterY() - r, b.exactCenterX() + r, b.exactCenterY() + r, p)
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/**
 * The shutter: the page's main action, so the lit round button. A disc of ink (#F2F2F2) inside a 1 px #4D4D4D ring at
 * the view's edge, filling its bounds. Pressed, the disc is soft (#B2B2B2); busy, the caller fades it.
 */
class ShutterDrawable(context: Context, private val pressed: Boolean = false) : Drawable() {
    private val d = context.resources.displayMetrics.density
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = max(1f, Math.round(d).toFloat())
        color = Nova.BORDER_STRONG
    }
    private val disc = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (pressed) Nova.TEXT_SOFT else Nova.TEXT }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return
        val cx = b.exactCenterX()
        val cy = b.exactCenterY()
        val outer = min(b.width(), b.height()) / 2f
        canvas.drawCircle(cx, cy, outer - ring.strokeWidth / 2, ring)
        canvas.drawCircle(cx, cy, outer * 0.8f, disc)
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/**
 * An on/off switch, square, after Nova's switch: off, a #141414 cell with a #333 line and a grey square at its start;
 * on, the lit frame (#B2B2B2 over 6% white) with a clay square at its end. The square slides between them (240 ms).
 * It fills its bounds.
 */
@SuppressLint("ViewConstructor") // made in code only
class GlassSwitch(c: Context) : View(c) {
    private val d = c.resources.displayMetrics.density
    private val track = RectF()
    private val knob = RectF()
    private val p = Paint()
    private var at = 0f
    private var slide: android.animation.ValueAnimator? = null

    var checked = false
        set(value) {
            if (field == value) return
            field = value
            slide?.cancel()
            val to = if (value) 1f else 0f
            if (isAttachedToWindow && isShown) {
                slide = android.animation.ValueAnimator.ofFloat(at, to).apply {
                    duration = 240
                    interpolator = Theme.ease()
                    addUpdateListener {
                        at = it.animatedValue as Float
                        invalidate()
                    }
                    start()
                }
            } else {
                at = to
                invalidate()
            }
        }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension((48 * d).roundToInt(), (28 * d).roundToInt())
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        track.set(0f, 0f, w.toFloat(), h.toFloat())
    }

    override fun onDraw(canvas: Canvas) {
        val line = max(1f, Math.round(d).toFloat())
        p.style = Paint.Style.FILL
        p.color = Scene.mix(RaisedDrawable.TRACK, 0xFF1C1C1C.toInt(), at)
        canvas.drawRect(track, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = line
        p.color = Scene.mix(Nova.BORDER, RaisedDrawable.FRAME, at)
        canvas.drawRect(track.left + line / 2, track.top + line / 2, track.right - line / 2, track.bottom - line / 2, p)
        val k = track.height() - 10 * d
        val x = track.left + 5 * d + (track.width() - 10 * d - k) * at
        knob.set(x, track.centerY() - k / 2, x + k, track.centerY() + k / 2)
        p.style = Paint.Style.FILL
        p.color = Scene.mix(Nova.BORDER_STRONG, Nova.KEY, at)
        canvas.drawRect(knob, p)
    }
}

/**
 * A ring of ticks, like a gauge on the driver display: [COUNT] ticks over 270°, lit in ink up to [fraction], the last
 * lit one in clay; the rest #262626. Square ends, no glow.
 */
@SuppressLint("ViewConstructor") // made in code only
class LedRing(c: Context) : View(c) {
    private val d = c.resources.displayMetrics.density
    private val lamp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }

    var fraction: Float? = null
        set(value) {
            field = value
            invalidate()
        }

    init {
        lamp.strokeWidth = 2.4f * d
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
            lamp.color = when {
                k == lit - 1 -> Nova.KEY
                k < lit -> Nova.TEXT
                else -> Nova.BORDER_SOFT
            }
            canvas.drawLine(x1, y1, x2, y2, lamp)
        }
    }

    private companion object {
        const val COUNT = 60
    }
}

/**
 * A round button's ring (44): 1 px #4D4D4D round a black face, #181818 while pressed; and, when [run], a light that
 * runs once round the ring (760 ms), white, clay at its head, fading as it goes: Nova's round button.
 */
class RingDrawable(context: Context) : Drawable() {
    private val d = context.resources.displayMetrics.density
    private val face = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = max(1f, Math.round(d).toFloat())
        color = Nova.BORDER_STRONG
    }
    private val light = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = max(1.5f, 1.5f * d)
    }
    private val oval = RectF()
    private var pressed = false
    private var started = -1L

    /** Runs the light once round the ring. */
    fun run() {
        started = android.os.SystemClock.uptimeMillis()
        invalidateSelf()
    }

    override fun isStateful() = true

    override fun onStateChange(state: IntArray): Boolean {
        val now = state.contains(android.R.attr.state_pressed)
        if (now == pressed) return false
        pressed = now
        invalidateSelf()
        return true
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return
        val r = min(b.width(), b.height()) / 2f - ring.strokeWidth / 2
        oval.set(b.exactCenterX() - r, b.exactCenterY() - r, b.exactCenterX() + r, b.exactCenterY() + r)
        face.color = if (pressed) Nova.PRESS else Nova.BG
        canvas.drawOval(oval, face)
        canvas.drawOval(oval, ring)
        if (started < 0) return
        val t = (android.os.SystemClock.uptimeMillis() - started) / RUN
        if (t >= 1f) {
            started = -1
            return
        }
        val e = 1f - (1f - t) * (1f - t) // ease-out
        val head = -90f + 360f * e
        val fade = if (t < 0.75f) 1f else 1f - (t - 0.75f) / 0.25f
        light.shader = android.graphics.SweepGradient(oval.centerX(), oval.centerY(),
            intArrayOf(0x00FFFFFF, Scene.alpha(0xFFFFFFFF.toInt(), fade), Scene.alpha(Nova.KEY, fade)), floatArrayOf(0f, 0.2f, 0.25f))
        canvas.save()
        canvas.rotate(head - 90f, oval.centerX(), oval.centerY())
        canvas.drawArc(oval, 0f, 90f, false, light)
        canvas.restore()
        invalidateSelf()
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    private companion object {
        const val RUN = 760f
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
