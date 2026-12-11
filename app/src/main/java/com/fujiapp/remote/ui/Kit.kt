package com.fujiapp.remote.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isGone
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.slider.LabelFormatter
import com.google.android.material.slider.Slider
import com.fujiapp.remote.model.CameraInfo

/** Small view builders for the Nova look, so every screen is put together the same way. */
object Kit {

    /** Nova's page: 16 at the sides. */
    const val PAGE_MARGIN = 16
    private const val PANEL_RADIUS = Nova.CARD_RADIUS
    /** Room at the foot of a page for the tab bar docked under it (72 dp, and a little air). */
    const val TAB_SPACE = 92
    /** The least room that clears the tab bar (72 dp and a little), for screens short of height. */
    const val TAB_CLEAR = 80

    val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

    fun lp(w: Int = MATCH, h: Int = WRAP, top: Int = 0, bottom: Int = 0, weight: Float = 0f) =
        LinearLayout.LayoutParams(w, h, weight).apply {
            topMargin = top
            bottomMargin = bottom
        }

    /** Text in Futura: Text Medium, or Bold for titles; [sizeSp] as tuned for Carbon+ ([Nova.sp]). */
    fun text(c: Context, value: CharSequence? = null, sizeSp: Float = 15f, color: Int = Nova.TEXT, bold: Boolean = false) =
        TextView(c).apply {
            text = value
            setTextSize(TypedValue.COMPLEX_UNIT_SP, Nova.sp(sizeSp))
            setTextColor(color)
            typeface = if (bold) Nova.bold(c) else Nova.regular(c)
            includeFontPadding = false
            setLineSpacing(Nova.dp(c, 3f), 1f)
        }

    /** A big figure: ink, Bold, tabular, tracked in a little (−0.02em), as the display's. */
    fun figure(c: Context, value: CharSequence? = null, sizeSp: Float = 56f): TextView =
        Theme.Chrome(c).apply {
            text = value
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp) // Chrome draws it at Futura's size itself
            setTextColor(Nova.TEXT)
            typeface = Nova.bold(c)
            includeFontPadding = false
            letterSpacing = -0.02f
        }

    fun label(c: Context, value: String, color: Int = Nova.MUTED, sizeSp: Float = 11f) =
        TextView(c).apply {
            text = value
            Nova.label(c, this, sizeSp, color)
            includeFontPadding = false
        }

    fun column(c: Context) = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }

    fun row(c: Context) = LinearLayout(c).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    /** A hairline: #262626, 1 px. */
    fun hairline(c: Context, color: Int = Nova.BORDER_SOFT) = View(c).apply {
        setBackgroundColor(color)
        layoutParams = LinearLayout.LayoutParams(MATCH, Math.max(1, Math.round(Nova.dp(c, 1f))))
    }

    /** A section heading: 13, Bold, spaced capitals (+0.1em), soft; 28 above and 12 below. */
    fun sectionTitle(c: Context, title: String) = TextView(c).apply {
        text = title
        isAllCaps = true
        typeface = Nova.bold(c)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        letterSpacing = 0.1f
        setTextColor(Nova.TEXT_SOFT)
        includeFontPadding = false
        layoutParams = lp(top = Nova.dpi(c, 28), bottom = Nova.dpi(c, 12))
    }

    /** A card to put rows in: flat #111, square. */
    fun panel(c: Context, padH: Int = 16, padV: Int = 4) = column(c).apply {
        background = Nova.glass(c, PANEL_RADIUS)
        setPadding(Nova.dpi(c, padH), Nova.dpi(c, padV), Nova.dpi(c, padH), Nova.dpi(c, padV))
    }

    /** A reading: label on the left, value on the right. */
    fun readout(c: Context, label: String, value: String) = row(c).apply {
        setPadding(0, Nova.dpi(c, 13), 0, Nova.dpi(c, 13))
        addView(text(c, label, 14f, Nova.MUTED), lp(0, weight = 1f))
        addView(
            text(c, value, 14f, Nova.TEXT).apply {
                gravity = Gravity.END
                setTextIsSelectable(true)
            },
            lp(0, weight = 1.3f),
        )
    }

    /**
     * A titled card of readings, laid out like the references' details: each label above its value, two to a line (a
     * long value takes the line), hairlines between lines.
     */
    fun sectionPanel(c: Context, section: CameraInfo.Section): View = column(c).apply {
        addView(sectionTitle(c, section.title))
        addView(panel(c, padV = 6).apply {
            addView(Layouts.fieldGrid(c, section.rows.map { it.label to it.value }))
        })
    }

    /** A strip of readouts side by side, as the display's: a label (10, capitals) over its figure (17), #262626 between. */
    fun readoutStrip(c: Context, items: List<Pair<String, String>>): View = row(c).apply {
        background = Nova.glass(c, PANEL_RADIUS)
        setPadding(0, Nova.dpi(c, 16), 0, Nova.dpi(c, 16))
        items.forEachIndexed { i, (label, value) ->
            if (i > 0) addView(View(c).apply { setBackgroundColor(Nova.BORDER_SOFT) }, LinearLayout.LayoutParams(Math.max(1, Nova.dpi(c, 1)), Nova.dpi(c, 36)))
            addView(column(c).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                addView(label(c, label, Nova.MUTED, 10f))
                addView(
                    text(c, value, 17f / Nova.FONT_SCALE, Nova.TEXT).apply {
                        gravity = Gravity.CENTER
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                    },
                    lp(top = Nova.dpi(c, 8)),
                )
            }, lp(0, weight = 1f))
        }
    }

    enum class Style { PRIMARY, SECONDARY, QUIET }

    /**
     * A button, square: filled in ink with black words (primary: the page's main action), a 1 px #333 line (secondary),
     * or words alone (quiet). Capitals, 12, Bold, +0.1em. Its label stays on one line, shrinking to fit a narrow button
     * rather than wrapping. [compact] is 44 dp tall instead of 48. It ticks.
     */
    fun button(c: Context, title: String, style: Style = Style.PRIMARY, icon: LineIcon.Kind? = null, compact: Boolean = false, onClick: () -> Unit) = TextView(c).apply {
        text = title
        val color = when (style) {
            Style.PRIMARY -> Nova.INK
            Style.SECONDARY -> Nova.TEXT
            Style.QUIET -> Nova.MUTED
        }
        isAllCaps = true
        typeface = Nova.bold(c)
        setTextColor(color)
        letterSpacing = 0.1f
        maxLines = 1
        Nova.autoSize(this, 7, 16)
        if (icon != null) {
            val size = Nova.dpi(c, if (compact) 16 else 18)
            setCompoundDrawablesRelative(IconDrawable(icon, color, c).apply { setBounds(0, 0, size, size) }, null, null, null)
            compoundDrawablePadding = Nova.dpi(c, 8)
        }
        gravity = Gravity.CENTER
        minHeight = Nova.dpi(c, if (compact) 44 else 48)
        setPadding(Nova.dpi(c, 18), 0, Nova.dpi(c, 18), 0)
        background = when (style) {
            Style.PRIMARY -> Nova.key(c, -1f)
            Style.SECONDARY -> Nova.dark(c, -1f)
            Style.QUIET -> Nova.pressable(Nova.box(c, 0, 0, 0f), Nova.box(c, Nova.PRESS, 0, 0f))
        }
        isClickable = true
        isFocusable = true
        setOnClickListener {
            Nova.feel(it)
            onClick()
        }
    }

    /**
     * A round button for an icon alone: for steps, closing, small actions (44 dp, thumb-sized). A 1 px #4D4D4D ring;
     * pressed, it ticks and a light runs once round the ring ([RingDrawable]).
     */
    fun iconButton(c: Context, icon: LineIcon.Kind, description: String, sizeDp: Int = 44, onClick: () -> Unit): View =
        LineIcon(c, icon, Nova.TEXT).apply {
            val pad = Nova.dpi(c, sizeDp) * 3 / 10
            setPadding(pad, pad, pad, pad)
            val ring = RingDrawable(c)
            background = ring
            isClickable = true
            isFocusable = true
            contentDescription = description
            setOnClickListener {
                Nova.feel(it)
                ring.run()
                onClick()
            }
            layoutParams = LinearLayout.LayoutParams(Nova.dpi(c, sizeDp), Nova.dpi(c, sizeDp))
        }

    /** Something that can't be used just now: 40% opacity, never another colour. */
    fun setEnabled(v: View, enabled: Boolean) {
        v.isEnabled = enabled
        v.alpha = if (enabled) 1f else 0.4f
    }

    /** A row's leading icon (22, soft), at the start of a settings row. */
    fun iconSquare(c: Context, icon: LineIcon.Kind): View = LineIcon(c, icon, Nova.TEXT_SOFT).apply {
        val pad = Nova.dpi(c, 6)
        setPadding(pad, pad, pad, pad)
        layoutParams = LinearLayout.LayoutParams(Nova.dpi(c, 34), Nova.dpi(c, 34)).apply { marginEnd = Nova.dpi(c, 14) }
    }

    /** A status dot, square: [sizeDp] is its view (the dot is a third of it). */
    fun led(c: Context, color: Int, sizeDp: Int = 18): View = View(c).apply {
        background = Nova.led(color)
        layoutParams = LinearLayout.LayoutParams(Nova.dpi(c, sizeDp), Nova.dpi(c, sizeDp))
    }

    /** A setting that's on or off: an icon, title and explanation, and a switch. */
    class Toggle(c: Context, title: String, detail: String?, icon: LineIcon.Kind? = null, private val onChange: (Boolean) -> Unit) {
        private val switch = GlassSwitch(c)
        var checked = false
            private set

        val view: View = row(c).apply {
            setPadding(0, Nova.dpi(c, 14), 0, Nova.dpi(c, 14))
            if (icon != null) addView(iconSquare(c, icon))
            addView(column(c).apply {
                addView(text(c, title, 15f, Nova.TEXT))
                if (detail != null) addView(text(c, detail, 12f, Nova.MUTED), lp(top = Nova.dpi(c, 5)))
            }, lp(0, weight = 1f).apply { marginEnd = Nova.dpi(c, 16) })
            addView(switch, LinearLayout.LayoutParams(WRAP, WRAP))
            isClickable = true
            setOnClickListener {
                if (isEnabled) {
                    Nova.feel(it, Nova.SWITCH)
                    onChange(!checked)
                }
            }
        }

        fun set(on: Boolean?) {
            checked = on == true
            switch.checked = checked
            switch.alpha = if (on == null) 0.4f else 1f
        }

        fun enable(on: Boolean) = setEnabled(view, on)
    }

    /**
     * A choice of a few, Nova's switch after a car's mode selector: cells side by side stepping black to grey, the lit
     * frame sliding to the choice with a glint, its word in clay and Bold, the others #8F8F8F. Every word is the same
     * size, the biggest up to 16 sp at which the longest fits its cell (see [SegmentTrack]). Tap a word or swipe
     * across; a change ticks.
     */
    class Segmented(c: Context, options: List<String>, private val onPick: (Int) -> Unit) {
        // typed, as each refers to the other
        private val items: List<TextView> = options.mapIndexed { i, o ->
            TextView(c).apply {
                text = o
                isAllCaps = true
                typeface = Nova.regular(c)
                setTextColor(Nova.OFF)
                includeFontPadding = false
                gravity = Gravity.CENTER
                maxLines = 1
                letterSpacing = 0.1f
                minHeight = Nova.dpi(c, 42)
                setPadding(Nova.dpi(c, 6), 0, Nova.dpi(c, 6), 0)
                isClickable = true
                setOnClickListener {
                    if (i == track.chosen) track.shine() // the chosen one again: the glint alone, as on the web
                    onPick(i)
                }
            }
        }
        private val track: SegmentTrack = SegmentTrack(c, items) { onPick(it) }
        val view: View = track.apply { items.forEach { addView(it, lp(0, weight = 1f)) } }

        fun select(index: Int) = track.select(index)
    }

    /**
     * A set of choices as equal cells: every option the same width and height, edge to edge across the row with equal
     * gaps (in as many even rows as it takes), square with a 1 px #333 line; the chosen one in the lit frame, its word
     * in clay, never bigger or smaller than the rest. Labels shrink to fit their cell. A change ticks.
     */
    class Chips(c: Context, private val options: List<String>, heightDp: Int = 38, private val onPick: (Int) -> Unit) {
        private val ctx = c
        private val grid = ChipGrid(c, Nova.dpi(c, CHIP_GAP), Nova.dpi(c, heightDp))
        private var chosen: Int? = null
        private val chips = options.mapIndexed { i, o ->
            label(c, o, Nova.OFF, 11f).apply {
                gravity = Gravity.CENTER
                maxLines = 1
                letterSpacing = 0.1f
                Nova.autoSize(this, 7, 12)
                setPadding(Nova.dpi(c, 8), 0, Nova.dpi(c, 8), 0)
                background = Theme.dark(c, Nova.CONTROL_RADIUS, false)
                isClickable = true
                setOnClickListener {
                    if (i != chosen) Nova.feel(it, Nova.SWITCH)
                    onPick(i)
                }
            }.also { grid.addView(it) }
        }
        val view: View = grid

        fun select(index: Int?) {
            chosen = index
            chips.forEachIndexed { i, chip ->
                val on = i == index
                chip.setTextColor(if (on) Nova.CLAY else Nova.TEXT_SOFT)
                chip.typeface = if (on) Nova.bold(ctx) else Nova.regular(ctx)
                chip.background = if (on) RaisedDrawable(ctx, 0f) else Theme.dark(ctx, Nova.CONTROL_RADIUS, false)
            }
        }

        fun enable(on: Boolean) {
            setEnabled(view, on)
            chips.forEach { it.isEnabled = on }
        }
    }

    private const val CHIP_GAP = 8

    /** A setting on a scale: title and value above, a slider below, clay up to its square ink thumb. */
    class SliderRow(
        c: Context,
        title: String,
        from: Float,
        to: Float,
        step: Float,
        private val format: (Float) -> String,
        private val onChange: (Float) -> Unit,
    ) {
        private val valueText = label(c, "", Nova.TEXT_SOFT, 11f)
        private val slider = Slider(c).apply {
            valueFrom = from
            valueTo = to
            stepSize = step
            value = from.coerceAtLeast(0f).coerceAtMost(to)
            labelBehavior = LabelFormatter.LABEL_GONE
            isTickVisible = false
            trackActiveTintList = ColorStateList.valueOf(Nova.KEY)
            trackInactiveTintList = ColorStateList.valueOf(Nova.BORDER)
            thumbTintList = ColorStateList.valueOf(Nova.ON)
            haloTintList = ColorStateList.valueOf(0x14FFFFFF)
            // A square ink thumb (if the slider won't take it, its own stays, tinted ink).
            runCatching { setCustomThumbDrawable(RoundedDrawable(Nova.ON, 0, 0f, 0f)) }
                .onFailure { com.fujiapp.remote.util.AppLog.add("slider thumb: ${it.message}") }
            addOnChangeListener { _, v, fromUser ->
                valueText.text = format(v)
                if (fromUser) onChange(v)
            }
        }
        val view: View = column(c).apply {
            setPadding(0, Nova.dpi(c, 10), 0, Nova.dpi(c, 2))
            addView(row(c).apply {
                addView(text(c, title, 14f, Nova.TEXT_SOFT), lp(0, weight = 1f))
                addView(valueText)
            })
            addView(slider, lp(top = Nova.dpi(c, 2)))
        }

        fun set(v: Float) {
            // The slider refuses a value off its step grid (a slot can hold, say, 5250K on a 100K grid).
            val from = slider.valueFrom
            val step = slider.stepSize
            val snapped = (from + Math.round((v - from) / step) * step).coerceIn(from, slider.valueTo)
            if (slider.value != snapped) slider.value = snapped
            valueText.text = format(snapped)
        }

        fun show(on: Boolean) {
            view.visibility = if (on) View.VISIBLE else View.GONE
        }
    }

    /** A setting picked from a list: an icon, the title, the choice and a chevron; tap to change. */
    class PickerRow(c: Context, title: String, icon: LineIcon.Kind? = null, onClick: () -> Unit) {
        private val valueText = text(c, "", 13f, Nova.MUTED).apply { gravity = Gravity.END }
        val view: View = row(c).apply {
            setPadding(0, Nova.dpi(c, 14), 0, Nova.dpi(c, 14))
            if (icon != null) addView(iconSquare(c, icon))
            addView(text(c, title, 15f, Nova.TEXT), lp(0, weight = 1f))
            addView(valueText, lp(Kit.WRAP))
            addView(LineIcon(c, LineIcon.Kind.CHEVRON_RIGHT, Nova.DIM), LinearLayout.LayoutParams(Nova.dpi(c, 18), Nova.dpi(c, 18)).apply { marginStart = Nova.dpi(c, 6) })
            isClickable = true
            setOnClickListener {
                Nova.feel(it)
                onClick()
            }
        }

        fun set(value: String) {
            valueText.text = value
        }

        fun show(on: Boolean) {
            view.visibility = if (on) View.VISIBLE else View.GONE
        }
    }

    /** A strip of color blocks: a recipe's palette at a glance. */
    fun palette(c: Context, colors: List<Int>, heightDp: Int = 8): View = row(c).apply {
        colors.forEachIndexed { i, color ->
            addView(View(c).apply { background = Nova.box(c, color, 0, 3f) }, LinearLayout.LayoutParams(0, Nova.dpi(c, heightDp), 1f).apply {
                if (i > 0) marginStart = Nova.dpi(c, 4)
            })
        }
    }

    /** A thin progress line in clay on #262626. */
    fun progress(c: Context) = LinearProgressIndicator(c).apply {
        isIndeterminate = true
        setIndicatorColor(Nova.KEY)
        trackColor = Nova.BORDER_SOFT
        trackThickness = Nova.dpi(c, 2)
        visibility = View.GONE
    }

    /** A scrolling page with Nova's margins; its foot clears the docked tab bar. */
    fun page(c: Context, content: LinearLayout): View = android.widget.ScrollView(c).apply {
        isFillViewport = true
        isVerticalScrollBarEnabled = false
        content.setPadding(Nova.dpi(c, PAGE_MARGIN), Nova.dpi(c, 8), Nova.dpi(c, PAGE_MARGIN), Nova.dpi(c, TAB_SPACE + 16))
        addView(content, FrameLayout.LayoutParams(MATCH, WRAP))
    }

    /** A big reading ([figure]): ink, Bold. */
    fun big(c: Context, value: String?, sizeSp: Float = 56f) = figure(c, value, sizeSp)
}

/**
 * Nova's switch: the options' cells stepping black to grey (#141414 → #1F1F1F; three: #121212, #1A1A1A, #232323) in a
 * 1 px #333 line; the lit frame (#B2B2B2 over 6% white) slides over the chosen option in 460 ms with a glint running
 * through it, the words blending from #8F8F8F to clay (Bold) as it reaches them. A change ticks. A swipe across the
 * switch picks the option under the finger ([onSwipe]).
 */
@SuppressLint("ViewConstructor") // made in code only
class SegmentTrack(c: Context, private val labels: List<TextView>, private val onSwipe: ((Int) -> Unit)? = null) : LinearLayout(c) {
    private val px = c.resources.displayMetrics.density
    private val line = kotlin.math.max(1f, Math.round(px).toFloat())
    private val paint = android.graphics.Paint()
    private val pill = android.graphics.RectF()
    private val raised = RaisedDrawable(c, 0f)
    private val slop = android.view.ViewConfiguration.get(c).scaledTouchSlop
    private var at = -1f
    private var target = -1
    private var glint = -1f
    private var slide: android.animation.ValueAnimator? = null
    private var shine: android.animation.ValueAnimator? = null
    private var downX = 0f
    private var swiping = false

    init {
        orientation = HORIZONTAL
        // the cells side by side as boxes, not lined up on their words' baselines (which pushed a smaller word down)
        isBaselineAligned = false
        setWillNotDraw(false)
        val p = line.toInt()
        setPadding(p, p, p, p)
    }

    /*
     * Every word in one size: the biggest, up to MAX_SP, at which the longest fits its cell when Bold, as the chosen
     * one is. Each word shrinking on its own made the long ones smaller than the short ones, and the chosen one
     * smaller again once it turned Bold, so the words changed size as the frame moved.
     */
    private var fittedTo = -1

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        if (w > 0 && w != fittedTo && labels.isNotEmpty()) {
            fittedTo = w
            fitLabels(w)
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    private fun fitLabels(w: Int) {
        val m = resources.displayMetrics
        fun px(sp: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, Nova.sp(sp), m)
        val cell = (w - paddingLeft - paddingRight) / labels.size.toFloat()
        val probe = android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { typeface = Nova.bold(context) }
        var size = px(MAX_SP)
        for (t in labels) {
            val word = t.transformationMethod?.getTransformation(t.text, t)?.toString() ?: t.text.toString() // in capitals
            val room = cell - t.paddingLeft - t.paddingRight - m.density // 1 dp to spare, so two words never break in two
            probe.letterSpacing = t.letterSpacing
            probe.textSize = size
            val width = probe.measureText(word)
            if (width > room && width > 0f) size = size * room / width // a word's width grows with its size
        }
        val fit = kotlin.math.floor(kotlin.math.max(px(MIN_SP), size))
        for (t in labels) if (t.textSize != fit) t.setTextSize(TypedValue.COMPLEX_UNIT_PX, fit)
    }

    private companion object {
        const val MIN_SP = 7f
        const val MAX_SP = 16f
    }

    /** Picks option [index]: the frame slides over to it, with a glint and a tick, when it was over another; it jumps there the first time. */
    fun select(index: Int) {
        if (index == target) return
        target = index
        slide?.cancel()
        if (at >= 0f && isAttachedToWindow && isShown) {
            Nova.feel(this, Nova.SWITCH)
            slide = android.animation.ValueAnimator.ofFloat(at, index.toFloat()).apply {
                duration = 460
                interpolator = Theme.ease()
                addUpdateListener {
                    at = it.animatedValue as Float
                    paintLabels()
                    invalidate()
                }
                start()
            }
            shine()
        } else {
            at = index.toFloat()
            paintLabels()
            invalidate()
        }
    }

    /** The option the frame is over, or -1 before the first [select]. */
    val chosen: Int get() = target

    /**
     * The glint: a band of light running left to right through the lit frame as it fades, over the words, on Nova's
     * ease, so it crosses quickly and bright and fades as the frame lands (the trip planner's, to the frame).
     */
    fun shine() {
        if (at < 0f || !isAttachedToWindow) return
        shine?.cancel()
        shine = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 760
            interpolator = Theme.ease()
            addUpdateListener {
                glint = it.animatedValue as Float
                invalidate()
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    glint = -1f
                    invalidate()
                }
            })
            start()
        }
    }

    private fun paintLabels() {
        labels.forEachIndexed { i, t ->
            val near = (1f - kotlin.math.abs(at - i)).coerceAtLeast(0f)
            t.setTextColor(Scene.mix(Nova.OFF, Nova.CLAY, near))
            val tf = if (near > 0.5f) Nova.bold(context) else Nova.regular(context)
            if (t.typeface != tf) t.typeface = tf
        }
    }

    override fun onInterceptTouchEvent(e: android.view.MotionEvent): Boolean {
        if (onSwipe == null) return false
        when (e.actionMasked) {
            android.view.MotionEvent.ACTION_DOWN -> {
                downX = e.x
                swiping = false
            }
            android.view.MotionEvent.ACTION_MOVE -> if (!swiping && kotlin.math.abs(e.x - downX) > slop) {
                swiping = true
                parent?.requestDisallowInterceptTouchEvent(true)
            }
        }
        return swiping
    }

    @SuppressLint("ClickableViewAccessibility") // the options stay clickable; this only follows a swipe across them
    override fun onTouchEvent(e: android.view.MotionEvent): Boolean {
        if (!swiping) return super.onTouchEvent(e)
        val n = labels.size
        val cell = (width - paddingLeft - paddingRight) / n.toFloat()
        val i = ((e.x - paddingLeft) / cell).toInt().coerceIn(0, n - 1)
        if (i != target) onSwipe?.invoke(i)
        if (e.actionMasked == android.view.MotionEvent.ACTION_UP || e.actionMasked == android.view.MotionEvent.ACTION_CANCEL) swiping = false
        return true
    }

    override fun onDraw(canvas: android.graphics.Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val n = labels.size
        if (w <= 0f || h <= 0f || n == 0) return
        val cell = (w - 2 * line) / n
        paint.style = android.graphics.Paint.Style.FILL
        for (i in 0 until n) {
            paint.color = when (n) {
                2 -> if (i == 0) 0xFF141414.toInt() else 0xFF1F1F1F.toInt()
                3 -> intArrayOf(0xFF121212.toInt(), 0xFF1A1A1A.toInt(), 0xFF232323.toInt())[i]
                else -> Scene.mix(0xFF121212.toInt(), 0xFF232323.toInt(), if (n == 1) 0f else i / (n - 1f))
            }
            canvas.drawRect(line + i * cell, line, line + (i + 1) * cell, h - line, paint)
        }
        paint.style = android.graphics.Paint.Style.STROKE
        paint.strokeWidth = line
        paint.color = Nova.BORDER
        canvas.drawRect(line / 2, line / 2, w - line / 2, h - line / 2, paint)
        if (at < 0f) return
        pill.set(at * cell, 0f, at * cell + cell + 2 * line, h)
        raised.setBounds(pill.left.toInt(), 0, pill.right.toInt(), h.toInt())
        raised.draw(canvas)
    }

    /** The glint goes over the words, as on the web, inside the frame's line. */
    override fun dispatchDraw(canvas: android.graphics.Canvas) {
        super.dispatchDraw(canvas)
        if (glint < 0f || at < 0f || pill.isEmpty) return
        // a band 45% of the frame wide, from just left of it to just past its right side, white at 32% fading to 0
        val inner = pill.width() - 2 * line
        val gw = inner * 0.45f
        val x = pill.left + line - gw + glint * inner * 1.44f
        canvas.save()
        canvas.clipRect(pill.left + line, pill.top + line, pill.right - line, pill.bottom - line)
        paint.style = android.graphics.Paint.Style.FILL
        paint.shader = android.graphics.LinearGradient(x, 0f, x + gw, 0f,
            intArrayOf(0x00FFFFFF, Scene.alpha(0xFFFFFFFF.toInt(), 0.32f * (1 - glint)), 0x00FFFFFF), null,
            android.graphics.Shader.TileMode.CLAMP)
        canvas.drawRect(x, pill.top, x + gw, pill.bottom, paint)
        paint.shader = null
        canvas.restore()
    }
}

/** Children laid out left to right, wrapping onto new lines: chips that all stay in view. */
@SuppressLint("ViewConstructor") // made in code only
class FlowLayout(c: Context, private val gapX: Int, private val gapY: Int) : ViewGroup(c) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val maxWidth = MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight
        var x = 0
        var y = 0
        var lineHeight = 0
        var widest = 0
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.isGone) continue
            measureChild(child, MeasureSpec.makeMeasureSpec(maxWidth, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
            if (x > 0 && x + child.measuredWidth > maxWidth) {
                x = 0
                y += lineHeight + gapY
                lineHeight = 0
            }
            x += child.measuredWidth + gapX
            widest = maxOf(widest, x - gapX)
            lineHeight = maxOf(lineHeight, child.measuredHeight)
        }
        val width = if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED) widest else maxWidth
        setMeasuredDimension(width + paddingLeft + paddingRight, resolveSize(y + lineHeight + paddingTop + paddingBottom, heightMeasureSpec))
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val maxWidth = r - l - paddingLeft - paddingRight
        var x = 0
        var y = 0
        var lineHeight = 0
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.isGone) continue
            if (x > 0 && x + child.measuredWidth > maxWidth) {
                x = 0
                y += lineHeight + gapY
                lineHeight = 0
            }
            child.layout(paddingLeft + x, paddingTop + y, paddingLeft + x + child.measuredWidth, paddingTop + y + child.measuredHeight)
            x += child.measuredWidth + gapX
            lineHeight = maxOf(lineHeight, child.measuredHeight)
        }
    }
}

/**
 * Equal cells in even rows: each child is given the same width and [cellHeight], spread edge to
 * edge with [gap] between them. With a fixed width it fills it, choosing the fewest rows whose cells
 * stay wide enough; given room to spare, it takes only what its widest label needs.
 */
@SuppressLint("ViewConstructor") // made in code only
class ChipGrid(c: Context, private val gap: Int, private val cellHeight: Int) : ViewGroup(c) {
    private val minCell = (56 * c.resources.displayMetrics.density).toInt()
    private var cols = 1
    private var cellWidth = 0

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val kids = (0 until childCount).map { getChildAt(it) }.filter { !it.isGone }
        val n = kids.size
        if (n == 0) {
            setMeasuredDimension(0, 0)
            return
        }
        val mode = MeasureSpec.getMode(widthMeasureSpec)
        val size = MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight
        val natural = kids.maxOf {
            it.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED), MeasureSpec.makeMeasureSpec(cellHeight, MeasureSpec.EXACTLY))
            it.measuredWidth
        }
        var width: Int
        if (mode == MeasureSpec.EXACTLY || (mode == MeasureSpec.AT_MOST && natural * n + gap * (n - 1) > size)) {
            width = size
            cols = n
            for (rows in 1..n) {
                val c = (n + rows - 1) / rows
                if (c <= MAX_COLUMNS && (width - gap * (c - 1)) / c >= minCell) {
                    cols = c
                    break
                }
                cols = 1
            }
            cellWidth = (width - gap * (cols - 1)) / cols
        } else {
            cols = n
            cellWidth = natural
            width = natural * n + gap * (n - 1)
        }
        val rows = (n + cols - 1) / cols
        kids.forEach { it.measure(MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(cellHeight, MeasureSpec.EXACTLY)) }
        setMeasuredDimension(width + paddingLeft + paddingRight, rows * cellHeight + (rows - 1) * gap + paddingTop + paddingBottom)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        var i = 0
        for (k in 0 until childCount) {
            val child = getChildAt(k)
            if (child.isGone) continue
            val x = paddingLeft + (i % cols) * (cellWidth + gap)
            val y = paddingTop + (i / cols) * (cellHeight + gap)
            child.layout(x, y, x + cellWidth, y + cellHeight)
            i++
        }
    }

    private companion object {
        const val MAX_COLUMNS = 5
    }
}
