package dev.designsystem.bottomnavigation

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import dev.designsystem.databinding.DsBottomNavigationItemBinding

internal class BottomNavigationItemView(context: Context) : LinearLayout(context) {
    private val icon: ImageView
    private val label: TextView

    init {
        val binding = DsBottomNavigationItemBinding.inflate(LayoutInflater.from(context), this, true)
        icon = binding.dsBottomNavigationIcon
        label = binding.dsBottomNavigationLabel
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
