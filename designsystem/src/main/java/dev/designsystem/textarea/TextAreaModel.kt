package dev.designsystem.textarea

enum class TextAreaStyle { NORMAL, TITLE1, TITLE2, TITLE3 }

data class TextAreaModel(
    val text: CharSequence = "",
    val style: TextAreaStyle = TextAreaStyle.NORMAL
)