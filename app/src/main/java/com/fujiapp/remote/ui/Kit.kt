package com.fujiapp.remote.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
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

    /** Nova's page: 18 at the sides. */
    const val PAGE_MARGIN = 18
    private const val PANEL_RADIUS = Nova.CARD_RADIUS
    /** Room at the foot of a page for the tab bar docked under it (70 dp, and a little air). */
    const val TAB_SPACE = 92
    /** The least room that clears the tab bar (70 dp and a little), for screens short of height. */
    const val TAB_CLEAR = 78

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

    /** A big figure in polished silver: white at the top of the figures turning to a cool silver at their foot. */
    fun figure(c: Context, value: CharSequence? = null, sizeSp: Float = 56f): TextView =
        Theme.Chrome(c).apply {
            text = value
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp) // Chrome draws it at Futura's size itself
            setTextColor(0xFFFFFFFF.toInt())
            typeface = Nova.bold(c)
            includeFontPadding = false
            letterSpacing = 0.01f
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

    /** A hairline: ice, 7%. */
    fun hairline(c: Context, color: Int = Nova.BORDER_SOFT) = View(c).apply {
        setBackgroundColor(color)
        layoutParams = LinearLayout.LayoutParams(MATCH, Math.max(1, Math.round(Nova.dp(c, 0.7f))))
    }

    /** A section heading: bold capitals in muted grey, 30 above and 12 below, 4 in from the card's edge. */
    fun sectionTitle(c: Context, title: String) = label(c, title, Nova.MUTED, 11.4f).apply {
        layoutParams = lp(top = Nova.dpi(c, 30), bottom = Nova.dpi(c, 12))
        setPadding(Nova.dpi(c, 4), 0, 0, 0)
    }

    /** A card to put rows in: navy glass that reads by its icy rim. */
    fun panel(c: Context, padH: Int = 18, padV: Int = 4) = column(c).apply {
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

    /** A strip of big readings side by side, like an exposure readout. */
    fun readoutStrip(c: Context, items: List<Pair<String, String>>): View = row(c).apply {
        background = Nova.glass(c, PANEL_RADIUS)
        setPadding(0, Nova.dpi(c, 16), 0, Nova.dpi(c, 16))
        items.forEachIndexed { i, (label, value) ->
            if (i > 0) addView(View(c).apply { setBackgroundColor(Nova.BORDER) }, LinearLayout.LayoutParams(Math.max(1, Nova.dpi(c, 1)), Nova.dpi(c, 36)))
            addView(column(c).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                addView(label(c, label, Nova.DIM, 10f))
                addView(
                    text(c, value, 17f, Nova.TEXT, bold = true).apply {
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
     * A button: lit, solid in the light (primary: the page's main action), dark navy glass with an icy rim
     * (secondary), or words alone (quiet). Its label stays on one line, shrinking to fit a narrow button rather than
     * wrapping. [compact] is 44 dp tall instead of 52, for screens that need the room.
     */
    fun button(c: Context, title: String, style: Style = Style.PRIMARY, icon: LineIcon.Kind? = null, compact: Boolean = false, onClick: () -> Unit) = TextView(c).apply {
        text = title
        val color = when (style) {
            Style.PRIMARY -> Nova.INK
            Style.SECONDARY -> Nova.TEXT
            Style.QUIET -> Nova.MUTED
        }
        Nova.label(c, this, 12f, color)
        letterSpacing = 0.16f
        maxLines = 1
        Nova.autoSize(this, 7, 12)
        if (icon != null) {
            val size = Nova.dpi(c, if (compact) 16 else 18)
            setCompoundDrawablesRelative(IconDrawable(icon, color, c).apply { setBounds(0, 0, size, size) }, null, null, null)
            compoundDrawablePadding = Nova.dpi(c, 8)
        }
        gravity = Gravity.CENTER
        minHeight = Nova.dpi(c, if (compact) 44 else 52)
        setPadding(Nova.dpi(c, 14), 0, Nova.dpi(c, 14), 0)
        background = when (style) {
            Style.PRIMARY -> Nova.key(c, -1f)
            Style.SECONDARY -> Nova.dark(c, -1f)
            Style.QUIET -> Nova.pressable(Nova.box(c, 0, 0, Nova.CONTROL_RADIUS), Theme.dark(c, Nova.CONTROL_RADIUS, true))
        }
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }

    /** A round button for an icon alone, in dark glass: for steps, closing, small actions (44 dp, thumb-sized). */
    fun iconButton(c: Context, icon: LineIcon.Kind, description: String, sizeDp: Int = 44, onClick: () -> Unit): View =
        LineIcon(c, icon, Nova.TEXT).apply {
            val pad = Nova.dpi(c, sizeDp) * 3 / 10
            setPadding(pad, pad, pad, pad)
            background = Nova.pressable(Nova.bubble(c), Nova.bubble(c, pressed = true))
            isClickable = true
            isFocusable = true
            contentDescription = description
            setOnClickListener {
                performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
            layoutParams = LinearLayout.LayoutParams(Nova.dpi(c, sizeDp), Nova.dpi(c, sizeDp))
        }

    /** Something that can't be used just now: 40% opacity, never another colour. */
    fun setEnabled(v: View, enabled: Boolean) {
        v.isEnabled = enabled
        v.alpha = if (enabled) 1f else 0.4f
    }

    /** A row's icon in a small disc of dark glass, at the start of a settings row. */
    fun iconSquare(c: Context, icon: LineIcon.Kind): View = LineIcon(c, icon, Nova.TEXT_SOFT).apply {
        val pad = Nova.dpi(c, 8)
        setPadding(pad, pad, pad, pad)
        background = Nova.disc(c)
        layoutParams = LinearLayout.LayoutParams(Nova.dpi(c, 34), Nova.dpi(c, 34)).apply { marginEnd = Nova.dpi(c, 14) }
    }

    /** A status lamp: [sizeDp] is the lamp with its glow (the dot is about a third of it). */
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
            setOnClickListener { if (isEnabled) onChange(!checked) }
        }

        fun set(on: Boolean?) {
            checked = on == true
            switch.checked = checked
            switch.alpha = if (on == null) 0.4f else 1f
        }

        fun enable(on: Boolean) = setEnabled(view, on)
    }

    /**
     * A choice of a few, after Worldly's segmented control: a recessed track with the options side by side, the chosen
     * one white on a raised pill that slides to it; the others a quiet slate.
     */
    class Segmented(c: Context, options: List<String>, private val onPick: (Int) -> Unit) {
        private val items = options.mapIndexed { i, o ->
            label(c, o, Nova.OFF, 12.5f).apply {
                gravity = Gravity.CENTER
                maxLines = 1
                letterSpacing = 0.14f
                Nova.autoSize(this, 7, 12)
                minHeight = Nova.dpi(c, 42)
                setPadding(Nova.dpi(c, 4), 0, Nova.dpi(c, 4), 0)
                isClickable = true
                setOnClickListener { onPick(i) }
            }
        }
        private val track = SegmentTrack(c, items)
        val view: View = track.apply { items.forEach { addView(it, lp(0, weight = 1f)) } }

        fun select(index: Int) = track.select(index)
    }

    /**
     * A set of choices as equal cells: every option the same width and height, edge to edge across the row with equal
     * gaps (in as many even rows as it takes), the chosen one lit but never bigger or smaller than the rest. Labels
     * shrink to fit their cell.
     */
    class Chips(c: Context, private val options: List<String>, heightDp: Int = 38, private val onPick: (Int) -> Unit) {
        private val ctx = c
        private val grid = ChipGrid(c, Nova.dpi(c, CHIP_GAP), Nova.dpi(c, heightDp))
        private val chips = options.mapIndexed { i, o ->
            label(c, o, Nova.OFF, 11f).apply {
                gravity = Gravity.CENTER
                maxLines = 1
                letterSpacing = 0.12f
                Nova.autoSize(this, 7, 11)
                setPadding(Nova.dpi(c, 8), 0, Nova.dpi(c, 8), 0)
                background = Theme.dark(c, Nova.CONTROL_RADIUS, false)
                isClickable = true
                setOnClickListener { onPick(i) }
            }.also { grid.addView(it) }
        }
        val view: View = grid

        fun select(index: Int?) {
            chips.forEachIndexed { i, chip ->
                val on = i == index
                chip.setTextColor(if (on) Nova.INK else Nova.TEXT_SOFT)
                chip.background = if (on) Nova.lit(ctx, Nova.CONTROL_RADIUS) else Theme.dark(ctx, Nova.CONTROL_RADIUS, false)
            }
        }

        fun enable(on: Boolean) {
            setEnabled(view, on)
            chips.forEach { it.isEnabled = on }
        }
    }

    private const val CHIP_GAP = 8

    /** A setting on a scale: title and value above, a slider in the light below. */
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
            trackInactiveTintList = ColorStateList.valueOf(Scene.alpha(Nova.ICE, 0.12f))
            thumbTintList = ColorStateList.valueOf(Nova.ON)
            haloTintList = ColorStateList.valueOf(Scene.alpha(Nova.KEY, 0.24f))
            // A round white thumb (if the slider won't take it, its own stays, tinted white).
            runCatching { setCustomThumbDrawable(RoundedDrawable(Nova.ON, 0, 0f, Nova.dp(c, 100f))) }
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
            setOnClickListener { onClick() }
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

    /** A thin progress line in the light. */
    fun progress(c: Context) = LinearProgressIndicator(c).apply {
        isIndeterminate = true
        setIndicatorColor(Nova.KEY)
        trackColor = Nova.BORDER
        trackThickness = Nova.dpi(c, 2)
        visibility = View.GONE
    }

    /**
     * A scrolling page with Nova's margins; its foot clears the docked tab bar, and its top fades out under the head as
     * it scrolls.
     */
    fun page(c: Context, content: LinearLayout): View = android.widget.ScrollView(c).apply {
        isFillViewport = true
        isVerticalScrollBarEnabled = false
        isVerticalFadingEdgeEnabled = true
        setFadingEdgeLength(Nova.dpi(c, 20))
        content.setPadding(Nova.dpi(c, PAGE_MARGIN), Nova.dpi(c, 8), Nova.dpi(c, PAGE_MARGIN), Nova.dpi(c, TAB_SPACE + 16))
        addView(content, FrameLayout.LayoutParams(MATCH, WRAP))
    }

    /** A big reading in polished silver ([figure]). */
    fun big(c: Context, value: String?, sizeSp: Float = 56f) = figure(c, value, sizeSp).apply {
        typeface = Typeface.create(Nova.regular(c), Typeface.NORMAL)
        letterSpacing = -0.01f
    }
}

/**
 * The segmented control's track (Worldly's): recessed, a breath lighter than the card, a faint line round it; the
 * raised pill over the chosen option slides to whatever is picked in 240 ms, the words blending from slate to white as
 * it reaches them.
 */
@SuppressLint("ViewConstructor") // made in code only
class SegmentTrack(c: Context, private val labels: List<TextView>) : LinearLayout(c) {
    private val px = c.resources.displayMetrics.density
    private val pad = 4 * px
    private val radius = 14 * px
    private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.DITHER_FLAG)
    private val box = android.graphics.RectF()
    private val pill = android.graphics.RectF()
    private val raised = RaisedDrawable(c, radius - pad * 0.6f)
    private var at = -1f
    private var target = -1
    private var slide: android.animation.ValueAnimator? = null

    init {
        orientation = HORIZONTAL
        setWillNotDraw(false)
        val p = pad.toInt()
        setPadding(p, p, p, p)
    }

    /** Picks option [index]: the pill slides over to it when it was over another, and jumps there the first time. */
    fun select(index: Int) {
        if (index == target) return
        target = index
        slide?.cancel()
        if (at >= 0f && isAttachedToWindow && isShown) {
            slide = android.animation.ValueAnimator.ofFloat(at, index.toFloat()).apply {
                duration = 240
                interpolator = android.view.animation.DecelerateInterpolator(1.6f)
                addUpdateListener {
                    at = it.animatedValue as Float
                    paintLabels()
                    invalidate()
                }
                start()
            }
        } else {
            at = index.toFloat()
            paintLabels()
            invalidate()
        }
    }

    private fun paintLabels() {
        labels.forEachIndexed { i, t -> t.setTextColor(Scene.mix(Nova.OFF, Nova.ON, (1f - kotlin.math.abs(at - i)).coerceAtLeast(0f))) }
    }

    override fun onDraw(canvas: android.graphics.Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val n = labels.size
        if (w <= 0f || h <= 0f || n == 0) return
        box.set(0f, 0f, w, h)
        paint.style = android.graphics.Paint.Style.FILL
        paint.color = RaisedDrawable.TRACK
        canvas.drawRoundRect(box, radius, radius, paint)
        paint.style = android.graphics.Paint.Style.STROKE
        paint.strokeWidth = kotlin.math.max(1f, px * 0.8f)
        paint.color = Scene.alpha(Nova.ICE, 0.05f)
        box.inset(px * 0.4f, px * 0.4f)
        canvas.drawRoundRect(box, radius, radius, paint)
        if (at < 0f) return
        val cell = (w - 2 * pad) / n
        pill.set(pad + at * cell, pad, pad + (at + 1) * cell, h - pad)
        // a soft shadow under the pill, then the pill
        paint.style = android.graphics.Paint.Style.FILL
        paint.color = 0x66000000
        paint.maskFilter = android.graphics.BlurMaskFilter(4 * px, android.graphics.BlurMaskFilter.Blur.NORMAL)
        val r = radius - pad * 0.6f
        canvas.save()
        canvas.translate(0f, 1.5f * px)
        canvas.drawRoundRect(pill, r, r, paint)
        canvas.restore()
        paint.maskFilter = null
        raised.setBounds(pill.left.toInt(), pill.top.toInt(), pill.right.toInt(), pill.bottom.toInt())
        raised.draw(canvas)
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
