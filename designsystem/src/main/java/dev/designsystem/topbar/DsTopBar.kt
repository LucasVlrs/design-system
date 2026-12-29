package dev.designsystem.topbar

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.TextView
import dev.designsystem.R
import dev.designsystem.databinding.DsTopBarBinding

class DsTopBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    private val viewModel: TopBarViewModel
    private val titleView: TextView
    private val back: ImageButton
    private val action: ImageButton
    private var backListener: View.OnClickListener? = null

    init {
        val binding = DsTopBarBinding.inflate(LayoutInflater.from(context), this, true)
        titleView = binding.dsTopBarTitle
        back = binding.dsTopBarBack
        action = binding.dsTopBarAction
        val a = context.obtainStyledAttributes(attrs, R.styleable.DsTopBar, defStyleAttr, 0)
        val model = try {
            TopBarModel(
                title = a.getString(R.styleable.DsTopBar_dsTopBarTitle).orEmpty(),
                showBack = a.getBoolean(R.styleable.DsTopBar_dsTopBarShowBack, true),
                actionIcon = a.getResourceId(R.styleable.DsTopBar_dsTopBarActionIcon, 0),
                actionDescription = a.getString(R.styleable.DsTopBar_dsTopBarActionDescription).orEmpty()
            )
        } finally { a.recycle() }
        viewModel = TopBarViewModel(model)
        back.setOnClickListener {
            val listener = backListener
            if (listener != null) listener.onClick(this) else findActivity()?.let {
                @Suppress("DEPRECATION")
                it.onBackPressed()
            }
        }
        bind(model)
    }

    fun bind(model: TopBarModel) {
        viewModel.model = model
        titleView.text = model.title
        back.visibility = if (model.showBack) View.VISIBLE else View.GONE
        action.visibility = if (model.actionIcon != 0) View.VISIBLE else View.GONE
        if (model.actionIcon != 0) action.setImageResource(model.actionIcon)
        action.contentDescription = model.actionDescription.ifBlank { context.getString(R.string.ds_action) }
    }

    fun setOnBackClickListener(listener: View.OnClickListener?) { backListener = listener }
    fun setOnActionClickListener(listener: View.OnClickListener?) { action.setOnClickListener(listener) }

    private fun findActivity(): Activity? {
        var current: Context = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            val base = current.baseContext
            if (base === current) return null
            current = base
        }
        return current as? Activity
    }
}
