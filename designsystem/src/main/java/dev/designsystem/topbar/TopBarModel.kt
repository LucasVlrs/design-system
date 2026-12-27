package dev.designsystem.topbar

data class TopBarModel(
    val title: String = "",
    val showBack: Boolean = true,
    val actionIcon: Int = 0,
    val actionDescription: String = ""
)