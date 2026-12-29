package dev.designsystem.bottomnavigation

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.widget.FrameLayout
import dev.designsystem.R
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Measures and positions the visible destinations along the navigation surface. */
class BottomNavigationLayout @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val surface = Path()
    private val curveHeight = dp(16f)

    var shape = BottomNavigationShape.STRAIGHT
        set(value) {
            field = value
            invalidate()
        }

    init {
        setWillNotDraw(false)
        clipChildren = true
    }

    private fun dp(value: Float) = value * resources.displayMetrics.density

    val slotWidth: Float
        get() = max(dp(48f), width / 5f).coerceAtMost(max(1f, width.toFloat()))

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val slot = max(dp(48f), measuredWidth / 5f).coerceAtMost(max(1f, measuredWidth.toFloat()))
        val childWidth = max(1, slot.roundToInt())
        val childHeight = min(measuredHeight, dp(52f).roundToInt())
        for (index in 0 until childCount) {
            getChildAt(index).measure(
                MeasureSpec.makeMeasureSpec(childWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(childHeight, MeasureSpec.EXACTLY)
            )
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        for (index in 0 until childCount) {
            val child = getChildAt(index)
            val x = (width - child.measuredWidth) / 2
            val y = height - child.measuredHeight
            child.layout(x, y, x + child.measuredWidth, y + child.measuredHeight)
        }
    }

    fun updateItems(position: Float, selectedColor: Int) {
        if (childCount == 0) return
        val selectedIndex = NavigationPosition.index(position, childCount)
        val inactiveColor = context.getColor(R.color.ds_bottom_navigation_inactive)
        for (index in 0 until childCount) {
            val child = getChildAt(index) as BottomNavigationItemView
            val distance = NavigationPosition.distance(index, position, childCount)
            val x = width / 2f + distance * slotWidth
            child.translationX = distance * slotWidth
            child.translationY = if (shape == BottomNavigationShape.CURVED) curveOffset(x) - curveHeight else 0f
            val emphasis = (1f - abs(distance)).coerceIn(0f, 1f)
            val opacity = ((width / 2f + slotWidth / 2f - abs(x - width / 2f)) / (slotWidth / 2f))
                .coerceIn(0f, 1f)
            val selected = index == selectedIndex
            child.updateAppearance(selected, if (selected) selectedColor else inactiveColor, 1f + 0.16f * emphasis, opacity)
        }
    }

    private fun curveOffset(x: Float): Float {
        if (shape == BottomNavigationShape.STRAIGHT || width == 0) return 0f
        val normalized = ((x - width / 2f) / (width / 2f)).coerceIn(-1f, 1f)
        return curveHeight * normalized * normalized
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paint.color = context.getColor(R.color.ds_white)
        surface.reset()
        surface.moveTo(0f, curveOffset(0f))
        if (shape == BottomNavigationShape.CURVED) {
            surface.quadTo(width / 2f, -curveHeight, width.toFloat(), curveOffset(width.toFloat()))
        } else {
            surface.lineTo(width.toFloat(), 0f)
        }
        surface.lineTo(width.toFloat(), height.toFloat())
        surface.lineTo(0f, height.toFloat())
        surface.close()
        canvas.drawPath(surface, paint)
    }
}
