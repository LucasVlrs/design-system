package dev.designsystem.bottomnavigation

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.TypedValue
import android.util.AttributeSet
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.accessibility.AccessibilityNodeInfo
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import dev.designsystem.R
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class DsBottomNavigation @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    private fun themePrimaryColor(): Int {
        val value = TypedValue()
        if (context.theme.resolveAttribute(android.R.attr.colorPrimary, value, true)) {
            if (value.resourceId != 0) return context.getColor(value.resourceId)
            if (value.type in TypedValue.TYPE_FIRST_COLOR_INT..TypedValue.TYPE_LAST_COLOR_INT) return value.data
        }
        return context.getColor(R.color.ds_primary)
    }

    private fun dp(value: Float) = value * resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var items: List<BottomNavigationItem> = emptyList()
    private var selected = 0
    private var position = 0f
    private var animator: ValueAnimator? = null
    private var downX = 0f
    private var downY = 0f
    private var startPosition = 0f
    private var dragging = false
    private var tracking = false
    private var selectionListener: ((BottomNavigationItem) -> Unit)? = null

    var selectedColor: Int = context.getColor(R.color.ds_primary)
        set(value) { field = value; render() }
    var showText: Boolean = true
        set(value) { field = value; rebuild() }
    var shape: BottomNavigationShape = BottomNavigationShape.STRAIGHT
        set(value) { field = value; render(); invalidate() }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DsBottomNavigation, defStyleAttr, 0)
        try {
            selectedColor = a.getColor(R.styleable.DsBottomNavigation_dsBottomNavigationColor,
                themePrimaryColor())
            showText = a.getBoolean(R.styleable.DsBottomNavigation_dsBottomNavigationShowText, true)
            shape = if (a.getInt(R.styleable.DsBottomNavigation_dsBottomNavigationShape, 0) == 1)
                BottomNavigationShape.CURVED else BottomNavigationShape.STRAIGHT
        } finally { a.recycle() }
        setWillNotDraw(false)
        clipChildren = true
        minimumHeight = dp(80f).roundToInt()
    }

    /** Replaces destinations. IDs must be unique. Initial selection does not notify. */
    fun setItems(items: List<BottomNavigationItem>, selectedId: String? = null) {
        require(items.map { it.id }.distinct().size == items.size) { "Destination IDs must be unique" }
        require(selectedId == null || items.any { it.id == selectedId }) { "Unknown destination ID" }
        animator?.cancel()
        this.items = items.toList()
        selected = if (selectedId == null) 0 else items.indexOfFirst { it.id == selectedId }
        position = selected.toFloat()
        dragging = false
        tracking = false
        rebuild()
    }

    fun setOnItemSelectedListener(listener: ((BottomNavigationItem) -> Unit)?) {
        selectionListener = listener
    }

    /** Selects a destination and notifies only when the selected ID changes. */
    fun selectItem(id: String, animate: Boolean = true) {
        val index = items.indexOfFirst { it.id == id }
        require(index >= 0) { "Unknown destination ID: $id" }
        val target = position + cyclicDistance(index.toFloat(), position)
        settle(target, animate)
    }

    val selectedItem: BottomNavigationItem? get() = items.getOrNull(selected)

    private fun rebuild() {
        removeAllViews()
        items.forEachIndexed { index, item ->
            val content = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                contentDescription = item.description.ifBlank { item.id }
                addView(ImageView(context).apply {
                    setImageResource(item.icon)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                }, LinearLayout.LayoutParams(dp(24f).roundToInt(), dp(24f).roundToInt()))
                if (showText && !item.label.isNullOrBlank()) {
                    addView(TextView(context).apply {
                        text = item.label
                        textSize = 12f
                        gravity = Gravity.CENTER
                        maxLines = 1
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    }, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
                }
                setOnClickListener {
                    val target = position + cyclicDistance(index.toFloat(), position)
                    settle(target, true)
                }
            }
            addView(content)
        }
        requestLayout()
        render()
    }

    private fun cyclicDistance(index: Float, from: Float): Float {
        if (items.size <= 1) return 0f
        val count = items.size.toFloat()
        val raw = index - from
        return raw - floor(raw / count + 0.5f) * count
    }

    private fun slotWidth(availableWidth: Int = width): Float = max(dp(48f), availableWidth / 5f).coerceAtMost(max(1f, availableWidth.toFloat()))

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val childWidth = max(1, slotWidth(measuredWidth).roundToInt())
        val childHeight = min(measuredHeight, dp(52f).roundToInt())
        for (i in 0 until childCount) {
            getChildAt(i).measure(
                MeasureSpec.makeMeasureSpec(childWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(childHeight, MeasureSpec.EXACTLY)
            )
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            val x = (width - child.measuredWidth) / 2
            val y = height - child.measuredHeight
            child.layout(x, y, x + child.measuredWidth, y + child.measuredHeight)
        }
        render()
    }

    private fun curve(x: Float): Float {
        if (shape == BottomNavigationShape.STRAIGHT || width <= 0) return 0f
        val normalized = ((x - width / 2f) / (width / 2f)).coerceIn(-1f, 1f)
        return dp(16f) * normalized * normalized
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paint.color = context.getColor(R.color.ds_white)
        path.reset()
        path.moveTo(0f, curve(0f))
        if (shape == BottomNavigationShape.CURVED) {
            path.quadTo(width / 2f, -dp(16f), width.toFloat(), curve(width.toFloat()))
        } else path.lineTo(width.toFloat(), 0f)
        path.lineTo(width.toFloat(), height.toFloat())
        path.lineTo(0f, height.toFloat())
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun render() {
        if (childCount == 0 || items.isEmpty()) return
        val nearest = modulo(position.roundToInt(), items.size)
        for (i in 0 until childCount) {
            val child = getChildAt(i) as LinearLayout
            val distance = cyclicDistance(i.toFloat(), position)
            val x = width / 2f + distance * slotWidth()
            child.translationX = distance * slotWidth()
            child.translationY = if (shape == BottomNavigationShape.CURVED) curve(x) - dp(16f) else 0f
            val emphasis = (1f - abs(distance)).coerceIn(0f, 1f)
            val scale = 1f + 0.16f * emphasis
            child.scaleX = scale
            child.scaleY = scale
            child.alpha = ((width / 2f + slotWidth() / 2f - abs(x - width / 2f)) / (slotWidth() / 2f)).coerceIn(0f, 1f)
            val tint = if (i == nearest) selectedColor else 0xff808080.toInt()
            (child.getChildAt(0) as ImageView).setColorFilter(tint)
            if (child.childCount > 1) (child.getChildAt(1) as TextView).setTextColor(tint)
            child.isSelected = i == nearest
            child.importantForAccessibility = if (child.alpha > 0f) View.IMPORTANT_FOR_ACCESSIBILITY_YES
                else View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
        invalidate()
    }

    private fun modulo(value: Int, count: Int) = ((value % count) + count) % count

    private fun settle(target: Float, animate: Boolean) {
        if (items.isEmpty()) return
        animator?.cancel()
        val next = modulo(target.roundToInt(), items.size)
        val changed = next != selected
        selected = next
        if (animate && abs(target - position) > 0.001f) {
            animator = ValueAnimator.ofFloat(position, target).apply {
                duration = 260
                interpolator = DecelerateInterpolator()
                addUpdateListener { position = it.animatedValue as Float; render() }
                start()
            }
        } else {
            position = target
            render()
        }
        if (changed) selectionListener?.invoke(items[next])
    }

    private fun begin(event: MotionEvent) {
        animator?.cancel()
        downX = event.x
        downY = event.y
        startPosition = position
        dragging = false
        tracking = true
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> begin(event)
            MotionEvent.ACTION_MOVE -> if (tracking && items.size > 1 &&
                abs(event.x - downX) > touchSlop && abs(event.x - downX) > abs(event.y - downY)) {
                dragging = true
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> tracking = false
        }
        return false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (items.isEmpty()) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> { if (!tracking) begin(event); return true }
            MotionEvent.ACTION_MOVE -> {
                if (!tracking) return false
                if (items.size > 1 && abs(event.x - downX) > touchSlop) dragging = true
                if (dragging) {
                    parent?.requestDisallowInterceptTouchEvent(true)
                    position = startPosition - (event.x - downX) / slotWidth()
                    render()
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (dragging) settle(if (event.actionMasked == MotionEvent.ACTION_CANCEL)
                    selected.toFloat() + cyclicDistance(selected.toFloat(), position)
                    else position.roundToInt().toFloat(), true)
                tracking = false
                dragging = false
                parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
        return true
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}



