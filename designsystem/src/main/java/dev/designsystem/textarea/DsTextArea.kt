package dev.designsystem.textarea

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.TextView
import dev.designsystem.R
import dev.designsystem.databinding.DsTextAreaBinding

class DsTextArea @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    private val textView: TextView

    init {
        val binding = DsTextAreaBinding.inflate(LayoutInflater.from(context), this, true)
        textView = binding.dsTextAreaText
        val a = context.obtainStyledAttributes(attrs, R.styleable.DsTextArea, defStyleAttr, 0)
        val model = try {
            TextAreaModel(
                a.getText(R.styleable.DsTextArea_dsTextAreaText) ?: "",
                TextAreaStyle.values().getOrElse(a.getInt(R.styleable.DsTextArea_dsTextAreaStyle, 0)) {
                    TextAreaStyle.NORMAL
                }
            )
        } finally { a.recycle() }
        bind(model)
    }

    fun bind(model: TextAreaModel) {
        textView.text = model.text
        val appearance = when (model.style) {
            TextAreaStyle.NORMAL -> R.style.DsTextAreaNormal
            TextAreaStyle.TITLE1 -> R.style.DsTextAreaTitle1
            TextAreaStyle.TITLE2 -> R.style.DsTextAreaTitle2
            TextAreaStyle.TITLE3 -> R.style.DsTextAreaTitle3
        }
        textView.setTextAppearance(appearance)
    }
}
