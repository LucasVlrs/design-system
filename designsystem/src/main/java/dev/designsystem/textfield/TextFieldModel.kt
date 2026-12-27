package dev.designsystem.textfield

enum class TextFieldType { TEXT, NUMERIC, DROPDOWN, SPECIAL }

data class TextFieldModel(
    val type: TextFieldType = TextFieldType.TEXT,
    val hint: String = "",
    val value: String = "",
    val mask: String = "",
    val options: List<String> = emptyList(),
    val enabled: Boolean = true
)