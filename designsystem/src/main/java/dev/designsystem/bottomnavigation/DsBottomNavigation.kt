package dev.designsystem.bottomnavigation

import android.animation.ValueAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import dev.designsystem.R
import dev.designsystem.databinding.DsBottomNavigationBinding
import kotlin.math.abs
import kotlin.math.roundToInt

class DsBottomNavigation @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    private val navigationLayout: BottomNavigationLayout
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var items = emptyList<BottomNavigationItem>()
    private var selectedIndex = 0
    private var position = 0f
    private var animator: ValueAnimator? = null
    private var onSelection: ((BottomNavigationItem) -> Unit)? = null

    private var downX = 0f
    private var downY = 0f
    private var dragStartPosition = 0f
    private var dragging = false
    private var tracking = false

    /** The design system primary color is the default highlight. */
    var selectedColor: Int = context.getColor(R.color.ds_primary)
        set(value) {
            field = value
            updateAppearance()
        }

    var showText: Boolean = true
        set(value) {
            if (field == value) return
            field = value
            rebuildItems()
        }

    var shape: BottomNavigationShape = BottomNavigationShape.STRAIGHT
        set(value) {
            field = value
            navigationLayout.shape = value
            updateAppearance()
        }

    init {
        val binding = DsBottomNavigationBinding.inflate(LayoutInflater.from(context), this, true)
        navigationLayout = binding.root as BottomNavigationLayout
        readAttributes(attrs, defStyleAttr)
    }

    private fun readAttributes(attrs: AttributeSet?, defStyleAttr: Int) {
        val attributes = context.obtainStyledAttributes(attrs, R.styleable.DsBottomNavigation, defStyleAttr, 0)
        try {
            selectedColor = attributes.getColor(
                R.styleable.DsBottomNavigation_dsBottomNavigationColor,
                context.getColor(R.color.ds_primary)
            )
            showText = attributes.getBoolean(R.styleable.DsBottomNavigation_dsBottomNavigationShowText, true)
            shape = if (attributes.getInt(R.styleable.DsBottomNavigation_dsBottomNavigationShape, 0) == 1)
                BottomNavigationShape.CURVED else BottomNavigationShape.STRAIGHT
        } finally {
            attributes.recycle()
        }
    }

    /** Replaces destinations. IDs must be unique. Initial selection does not notify. */
    fun setItems(items: List<BottomNavigationItem>, selectedId: String? = null) {
        require(items.map { it.id }.distinct().size == items.size) { "Destination IDs must be unique" }
        require(selectedId == null || items.any { it.id == selectedId }) { "Unknown destination ID" }
        animator?.cancel()
        this.items = items.toList()
        selectedIndex = if (selectedId == null) 0 else items.indexOfFirst { it.id == selectedId }
        position = selectedIndex.toFloat()
        tracking = false
        dragging = false
        rebuildItems()
    }

    fun setOnItemSelectedListener(listener: ((BottomNavigationItem) -> Unit)?) {
        onSelection = listener
    }

    val selectedItem: BottomNavigationItem? get() = items.getOrNull(selectedIndex)

    /** Selects a destination and notifies when the selected ID changes. */
    fun selectItem(id: String, animate: Boolean = true) {
        val index = items.indexOfFirst { it.id == id }
        require(index >= 0) { "Unknown destination ID: $id" }
        selectIndex(index, animate)
    }

    private fun rebuildItems() {
        navigationLayout.removeAllViews()
        items.forEachIndexed { index, item ->
            val view = BottomNavigationItemView(context)
            view.bind(item, showText) { selectIndex(index, true) }
            navigationLayout.addView(view)
        }
        updateAppearance()
    }

    private fun selectIndex(index: Int, animate: Boolean) {
        val target = NavigationPosition.nearestPosition(index, position, items.size)
        settle(target, animate)
    }

    private fun settle(target: Float, animate: Boolean) {
        if (items.isEmpty()) return
        animator?.cancel()
        val nextIndex = NavigationPosition.index(target, items.size)
        val changed = nextIndex != selectedIndex
        selectedIndex = nextIndex
        if (animate && abs(target - position) > 0.001f) {
            animateTo(target)
        } else {
            position = target
            updateAppearance()
        }
        if (changed) onSelection?.invoke(items[nextIndex])
    }

    private fun animateTo(target: Float) {
        animator = ValueAnimator.ofFloat(position, target).apply {
            duration = 260
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                position = it.animatedValue as Float
                updateAppearance()
            }
            start()
        }
    }

    private fun updateAppearance() {
        navigationLayout.updateItems(position, selectedColor)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        updateAppearance()
    }

    private fun beginGesture(event: MotionEvent) {
        animator?.cancel()
        downX = event.x
        downY = event.y
        dragStartPosition = position
        dragging = false
        tracking = true
    }

    private fun isHorizontalDrag(event: MotionEvent): Boolean {
        val horizontal = abs(event.x - downX)
        return items.size > 1 && horizontal > touchSlop && horizontal > abs(event.y - downY)
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> beginGesture(event)
            MotionEvent.ACTION_MOVE -> if (tracking && isHorizontalDrag(event)) {
                dragging = true
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (tracking && !dragging) restoreSelection()
                tracking = false
            }
        }
        return false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (items.isEmpty()) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (!tracking) beginGesture(event)
            }
            MotionEvent.ACTION_MOVE -> {
                if (!tracking) return false
                if (isHorizontalDrag(event)) dragging = true
                if (dragging) moveGesture(event)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> finishGesture(event.actionMasked == MotionEvent.ACTION_CANCEL)
        }
        return true
    }

    private fun moveGesture(event: MotionEvent) {
        parent?.requestDisallowInterceptTouchEvent(true)
        position = dragStartPosition - (event.x - downX) / navigationLayout.slotWidth
        updateAppearance()
    }

    private fun finishGesture(cancelled: Boolean) {
        if (dragging && !cancelled) settle(position.roundToInt().toFloat(), true)
        else restoreSelection()
        tracking = false
        dragging = false
        parent?.requestDisallowInterceptTouchEvent(false)
    }

    private fun restoreSelection() {
        if (items.isEmpty()) return
        val target = NavigationPosition.nearestPosition(selectedIndex, position, items.size)
        settle(target, true)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
