package dev.designsystem.button

enum class ButtonType { PRIMARY, SECONDARY }
enum class ButtonSize { SMALL, MEDIUM, LARGE }
enum class ButtonIconPosition { LEFT, RIGHT }

data class ButtonModel(
    val text: String = "",
    val type: ButtonType = ButtonType.PRIMARY,
    val size: ButtonSize = ButtonSize.MEDIUM,
    val icon: Int = 0,
    val iconPosition: ButtonIconPosition = ButtonIconPosition.LEFT,
    val enabled: Boolean = true,
    val description: String = ""
)