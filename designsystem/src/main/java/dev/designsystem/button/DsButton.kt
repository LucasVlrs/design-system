package dev.designsystem.button

import android.content.Context
import android.util.AttributeSet
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import dev.designsystem.R

class DsButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr, R.style.DsButtonHost) {
    private val viewModel: ButtonViewModel

    constructor(context: Context, model: ButtonModel) : this(context) {
        bind(model)
    }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.DsButton, defStyleAttr, 0)
        val model = try {
            val left = a.getResourceId(R.styleable.DsButton_dsButtonIconLeft, 0)
            val right = a.getResourceId(R.styleable.DsButton_dsButtonIconRight, 0)
            require(left == 0 || right == 0) { "Use apenas um ícone no botão." }
            ButtonModel(
                text = a.getString(R.styleable.DsButton_dsButtonText).orEmpty(),
                type = ButtonType.values().getOrElse(a.getInt(R.styleable.DsButton_dsButtonType, 0)) { ButtonType.PRIMARY },
                size = ButtonSize.values().getOrElse(a.getInt(R.styleable.DsButton_dsButtonSize, 1)) { ButtonSize.MEDIUM },
                icon = if (left != 0) left else right,
                iconPosition = if (right != 0) ButtonIconPosition.RIGHT else ButtonIconPosition.LEFT,
                enabled = isEnabled,
                description = a.getString(R.styleable.DsButton_dsButtonDescription) ?: contentDescription?.toString().orEmpty()
            )
        } finally { a.recycle() }
        viewModel = ButtonViewModel(model)
        isFocusable = true
        inflateVisual(model)
        updateContent(model)
    }

    fun bind(model: ButtonModel) {
        val previous = viewModel.model
        viewModel.model = model
        if (previous.size != model.size || previous.type != model.type) inflateVisual(model)
        updateContent(model)
    }

    private fun inflateVisual(model: ButtonModel) {
        val size = when (model.size) {
            ButtonSize.SMALL -> R.style.DsButtonSmall
            ButtonSize.MEDIUM -> R.style.DsButtonMedium
            ButtonSize.LARGE -> R.style.DsButtonLarge
        }
        val type = when (model.type) {
            ButtonType.PRIMARY -> R.style.DsButtonPrimary
            ButtonType.SECONDARY -> R.style.DsButtonSecondary
        }
        val themed = ContextThemeWrapper(ContextThemeWrapper(context, size), type)
        removeAllViews()
        LayoutInflater.from(context).cloneInContext(themed).inflate(R.layout.ds_button, this, true)
        getChildAt(0).isDuplicateParentStateEnabled = true
    }

    private fun updateContent(model: ButtonModel) {
        val label = findViewById<TextView>(R.id.ds_button_text)
        val left = findViewById<ImageView>(R.id.ds_button_left)
        val right = findViewById<ImageView>(R.id.ds_button_right)
        label.text = model.text
        label.visibility = if (model.text.isBlank()) View.GONE else View.VISIBLE
        left.visibility = View.GONE
        right.visibility = View.GONE
        if (model.icon != 0) {
            val icon = if (model.iconPosition == ButtonIconPosition.LEFT) left else right
            icon.setImageResource(model.icon)
            icon.visibility = View.VISIBLE
        }
        val hasContent = model.text.isNotBlank() || model.icon != 0
        isEnabled = model.enabled && hasContent
        isClickable = isEnabled
        contentDescription = model.description.ifBlank { model.text }.takeIf { it.isNotBlank() }
    }

    override fun performClick(): Boolean = if (isEnabled) super.performClick() else false
    override fun getAccessibilityClassName(): CharSequence = android.widget.Button::class.java.name
}