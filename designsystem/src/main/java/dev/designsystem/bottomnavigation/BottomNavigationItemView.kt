package dev.designsystem.bottomnavigation

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import dev.designsystem.R

internal class BottomNavigationItemView(context: Context) : LinearLayout(context) {
    private val icon: ImageView
    private val label: TextView

    init {
        LayoutInflater.from(context).inflate(R.layout.ds_bottom_navigation_item, this, true)
        // The XML root supplies the content and its interaction semantics.
        val content = getChildAt(0)
        icon = content.findViewById(R.id.ds_bottom_navigation_icon)
        label = content.findViewById(R.id.ds_bottom_navigation_label)
        orientation = VERTICAL
        gravity = android.view.Gravity.CENTER
        isFocusable = true
        isClickable = true
    }

    fun bind(item: BottomNavigationItem, showText: Boolean, onClick: () -> Unit) {
        icon.setImageResource(item.icon)
        label.text = item.label
        label.visibility = if (showText && !item.label.isNullOrBlank()) View.VISIBLE else View.GONE
        contentDescription = item.description.ifBlank { item.id }
        setOnClickListener { onClick() }
    }

    fun updateAppearance(selected: Boolean, color: Int, scale: Float, opacity: Float) {
        icon.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN)
        label.setTextColor(color)
        scaleX = scale
        scaleY = scale
        alpha = opacity
        isSelected = selected
        importantForAccessibility = if (opacity > 0f) View.IMPORTANT_FOR_ACCESSIBILITY_YES
            else View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    }
}
