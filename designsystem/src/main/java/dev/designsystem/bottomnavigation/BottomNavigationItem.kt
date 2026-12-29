package dev.designsystem.bottomnavigation

import androidx.annotation.DrawableRes

/** A destination identifier is returned to the host when selection changes. */
data class BottomNavigationItem(
    val id: String,
    @DrawableRes
    val icon: Int,
    val label: String? = null,
    val description: String = label.orEmpty()
)

enum class BottomNavigationShape { STRAIGHT, CURVED }
