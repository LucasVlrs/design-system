package dev.designsystem.textfield

class TextFieldViewModel(initial: TextFieldModel = TextFieldModel()) {
    var model: TextFieldModel = initial
        private set
    var mask: InputMask? = null
        private set

    init { bind(initial) }

    fun bind(model: TextFieldModel) {
        val formatter = if (model.type == TextFieldType.SPECIAL) InputMask(model.mask) else null
        mask = formatter
        this.model = model.copy(value = normalize(model.value, model.type))
    }

    fun update(value: String): Boolean {
        val normalized = normalize(value, model.type)
        if (normalized == model.value) return false
        model = model.copy(value = normalized)
        return true
    }

    val rawValue: String
        get() = mask?.format(model.value)?.raw ?: model.value

    private fun normalize(value: String, type: TextFieldType): String = when (type) {
        TextFieldType.SPECIAL -> mask?.format(value)?.text.orEmpty()
        TextFieldType.NUMERIC -> value.filter { it.isDigit() }
        else -> value
    }
}