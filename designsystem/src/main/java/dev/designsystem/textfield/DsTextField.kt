package dev.designsystem.textfield

import android.content.Context
import android.os.Parcel
import android.os.Parcelable
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.text.method.TextKeyListener
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.FrameLayout
import android.widget.ImageView
import dev.designsystem.R
import dev.designsystem.databinding.DsTextFieldBinding

class DsTextField @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    private lateinit var input: AutoCompleteTextView
    private val dropdown: ImageView
    private val viewModel = TextFieldViewModel()
    private var updating = false
    private var listener: ((String) -> Unit)? = null

    val value: String get() = viewModel.model.value
    val rawValue: String get() = viewModel.rawValue

    init {
        val binding = DsTextFieldBinding.inflate(LayoutInflater.from(context), this, true)
        getChildAt(0).isDuplicateParentStateEnabled = true
        input = binding.dsTextFieldInput
        dropdown = binding.dsTextFieldDropdown
        val a = context.obtainStyledAttributes(attrs, R.styleable.DsTextField, defStyleAttr, 0)
        val model = try {
            TextFieldModel(
                type = TextFieldType.values().getOrElse(a.getInt(R.styleable.DsTextField_dsTextFieldType, 0)) {
                    TextFieldType.TEXT
                },
                hint = a.getString(R.styleable.DsTextField_android_hint).orEmpty(),
                value = a.getString(R.styleable.DsTextField_dsTextFieldValue).orEmpty(),
                mask = a.getString(R.styleable.DsTextField_dsTextFieldMask).orEmpty(),
                options = a.getTextArray(R.styleable.DsTextField_dsTextFieldOptions)?.map { it.toString() }.orEmpty(),
                enabled = isEnabled
            )
        } finally { a.recycle() }

        input.onFocusChangeListener = View.OnFocusChangeListener { _, focused -> isActivated = focused }
        bind(model)
        input.addTextChangedListener(MaskWatcher())
    }

    fun bind(model: TextFieldModel) {
        viewModel.bind(model)
        updating = true
        try {
            val isDropdown = model.type == TextFieldType.DROPDOWN
            input.dismissDropDown()
            input.hint = model.hint
            input.keyListener = TextKeyListener.getInstance()
            input.inputType = if (model.type == TextFieldType.NUMERIC) {
                InputType.TYPE_CLASS_NUMBER
            } else {
                InputType.TYPE_CLASS_TEXT
            }
            if (model.type == TextFieldType.SPECIAL) {
                // Keep punctuation in the editable text while requesting a numeric keyboard.
                input.setRawInputType(if (model.mask.contains('X')) {
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                } else InputType.TYPE_CLASS_NUMBER)
            }
            if (isDropdown) input.keyListener = null
            input.showSoftInputOnFocus = !isDropdown
            input.isCursorVisible = !isDropdown
            input.setAdapter(if (isDropdown) {
                ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, model.options)
            } else null)
            input.setOnClickListener(if (isDropdown) View.OnClickListener { showOptions() } else null)
            setOnClickListener(if (isDropdown) View.OnClickListener { showOptions() } else null)
            isClickable = isDropdown
            dropdown.visibility = if (isDropdown) View.VISIBLE else View.GONE
            isEnabled = model.enabled
            input.isEnabled = model.enabled
            input.setText(viewModel.model.value, false)
            input.setSelection(input.length())
        } finally { updating = false }
    }

    fun setValue(value: String, notify: Boolean = true) {
        val changed = viewModel.update(value)
        updating = true
        try {
            input.setText(viewModel.model.value, false)
            input.setSelection(input.length())
        } finally { updating = false }
        if (changed && notify) listener?.invoke(viewModel.model.value)
    }

    fun setOnValueChangedListener(listener: ((String) -> Unit)?) {
        this.listener = listener
    }

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        if (::input.isInitialized) {
            input.isEnabled = enabled
            if (!enabled) input.dismissDropDown()
        }
    }

    private fun showOptions() {
        if (!isEnabled || viewModel.model.options.isEmpty()) return
        input.dropDownWidth = input.width
        input.requestFocus()
        input.showDropDown()
    }

    private inner class MaskWatcher : TextWatcher {
        private var previous = ""
        private var start = 0
        private var removed = 0
        private var inserted = 0

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            previous = s?.toString().orEmpty()
            this.start = start
            removed = count
            inserted = after
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

        override fun afterTextChanged(s: Editable?) {
            if (updating || s == null) return
            val current = s.toString()
            val mask = viewModel.mask
            if (mask != null) {
                var cursor = input.selectionEnd.coerceIn(0, current.length)
                var result = mask.format(current)
                var rawCursor = mask.format(current.take(cursor)).raw.length
                // Deleting a separator also deletes the preceding input character.
                if (removed > 0 && inserted == 0) {
                    val old = mask.format(previous)
                    val removedSlots = old.positions.any { it in start until (start + removed) }
                    val preceding = old.positions.indexOfLast { it < start }
                    if (!removedSlots && preceding >= 0) {
                        result = mask.format(old.raw.removeRange(preceding, preceding + 1))
                        rawCursor = preceding
                    }
                }
                if (result.text != current) {
                    cursor = when {
                        rawCursor >= result.raw.length -> result.text.length
                        rawCursor == 0 -> 0
                        else -> result.positions[rawCursor - 1] + 1
                    }
                    updating = true
                    try {
                        input.setText(result.text, false)
                        input.setSelection(cursor.coerceIn(0, input.length()))
                    } finally { updating = false }
                }
            }
            if (viewModel.update(input.text.toString())) listener?.invoke(viewModel.model.value)
        }
    }

    override fun onSaveInstanceState(): Parcelable =
        SavedState(super.onSaveInstanceState()).also { it.value = value }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state is SavedState) {
            super.onRestoreInstanceState(state.superState)
            setValue(state.value.orEmpty(), notify = false)
        } else super.onRestoreInstanceState(state)
    }

    private class SavedState : BaseSavedState {
        var value: String? = null
        constructor(superState: Parcelable?) : super(superState)
        private constructor(parcel: Parcel) : super(parcel) { value = parcel.readString() }
        override fun writeToParcel(out: Parcel, flags: Int) {
            super.writeToParcel(out, flags)
            out.writeString(value)
        }
        companion object CREATOR : Parcelable.Creator<SavedState> {
            override fun createFromParcel(parcel: Parcel) = SavedState(parcel)
            override fun newArray(size: Int): Array<SavedState?> = arrayOfNulls(size)
        }
    }
}
