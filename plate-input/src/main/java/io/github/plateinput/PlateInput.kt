package io.github.plateinput

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import androidx.core.view.isVisible

/** Entry point for binding the plate keyboard to any ordinary [EditText]. */
public object PlateInput {
    @JvmStatic
    @JvmOverloads
    public fun bind(
        activity: Activity,
        editText: EditText,
        options: PlateInputOptions = PlateInputOptions(),
    ): PlateInputBinding {
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        val keyboard = PlateKeyboardView(activity).apply {
            visibility = View.GONE
            elevation = 12f * resources.displayMetrics.density
        }
        root.addView(
            keyboard,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM,
            ),
        )
        return PlateInputBinding(editText, keyboard, options) {
            root.removeView(keyboard)
        }
    }

    @JvmStatic
    @JvmOverloads
    public fun bind(
        editText: EditText,
        keyboard: PlateKeyboardView,
        options: PlateInputOptions = PlateInputOptions(),
    ): PlateInputBinding = PlateInputBinding(editText, keyboard, options)

}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** A disposable relationship between one text field and one plate keyboard. */
public class PlateInputBinding internal constructor(
    public val editText: EditText,
    public val keyboard: PlateKeyboardView,
    public val options: PlateInputOptions,
    private val onDispose: (() -> Unit)? = null,
) : AutoCloseable {

    private val originalFilters: Array<InputFilter> = editText.filters
    private val originalShowSoftInputOnFocus: Boolean = editText.showSoftInputOnFocus
    private var disposed = false
    private var currentType = options.initialType

    public val type: PlateType get() = currentType
    public val isShowing: Boolean get() = keyboard.isVisible

    private val textWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        override fun afterTextChanged(s: Editable?) {
            keyboard.updateInput(s ?: "", editText.selectionStart.coerceAtLeast(0))
        }
    }

    private val focusListener = android.view.ViewTreeObserver.OnGlobalFocusChangeListener { old, new ->
        when {
            new === editText -> show()
            old === editText && options.hideOnFocusLoss -> hide()
        }
    }

    init {
        require(options.enabledTypes.isNotEmpty()) { "enabledTypes must not be empty" }
        if (currentType !in options.enabledTypes) currentType = options.enabledTypes.first()
        editText.showSoftInputOnFocus = false
        editText.filters = originalFilters + InputFilter.LengthFilter(8)
        editText.addTextChangedListener(textWatcher)
        editText.rootView.viewTreeObserver.addOnGlobalFocusChangeListener(focusListener)
        keyboard.style = options.style
        keyboard.plateType = currentType
        keyboard.updateInput(editText.text, editText.selectionStart.coerceAtLeast(0))
        keyboard.onPlateKeyListener = OnPlateKeyListener(::handleKey)
        if (editText.hasFocus()) show()
    }

    public fun show() {
        if (disposed) return
        val inputMethod = editText.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethod.hideSoftInputFromWindow(editText.windowToken, 0)
        keyboard.visibility = View.VISIBLE
        keyboard.updateInput(editText.text, editText.selectionStart.coerceAtLeast(0))
    }

    public fun hide() {
        keyboard.visibility = View.GONE
    }

    public fun setType(type: PlateType) {
        require(type in options.enabledTypes) { "$type is not enabled" }
        currentType = type
        keyboard.plateType = type
        options.onTypeChanged?.invoke(type)
    }

    public fun validate(): PlateValidation = PlateValidator.validate(editText.text, currentType)

    private fun handleKey(key: PlateKey) {
        when (key) {
            is PlateKey.Character -> insert(key.value)
            PlateKey.Delete -> deleteSelectionOrPreviousCodePoint()
            PlateKey.Done -> finishInput()
            PlateKey.SwitchType -> switchType()
        }
    }

    private fun insert(value: String) {
        val editable = editText.text
        val start = editText.selectionStart.coerceAtLeast(0).coerceAtMost(editable.length)
        val end = editText.selectionEnd.coerceAtLeast(0).coerceAtMost(editable.length)
        val from = minOf(start, end)
        val to = maxOf(start, end)
        if (editable.length - (to - from) + value.length > 8) return
        editable.replace(from, to, value)
        editText.setSelection((from + value.length).coerceAtMost(editable.length))
    }

    private fun deleteSelectionOrPreviousCodePoint() {
        val editable = editText.text
        val start = editText.selectionStart.coerceAtLeast(0).coerceAtMost(editable.length)
        val end = editText.selectionEnd.coerceAtLeast(0).coerceAtMost(editable.length)
        val from = minOf(start, end)
        val to = maxOf(start, end)
        when {
            from != to -> editable.delete(from, to)
            from > 0 -> {
                val deleteFrom = Character.offsetByCodePoints(editable, from, -1)
                editable.delete(deleteFrom, from)
            }
        }
    }

    private fun finishInput() {
        val validation = validate()
        if (options.validateOnDone && !validation.isValid) {
            editText.error = validation.message
        } else {
            editText.error = null
            if (options.dismissOnDone) hide()
        }
        options.onDone?.invoke(validation)
    }

    private fun switchType() {
        val available = PlateType.entries.filter(options.enabledTypes::contains)
        val index = available.indexOf(currentType).coerceAtLeast(0)
        setType(available[(index + 1) % available.size])
    }

    public fun dispose() {
        if (disposed) return
        disposed = true
        val observer = editText.rootView.viewTreeObserver
        if (observer.isAlive) observer.removeOnGlobalFocusChangeListener(focusListener)
        editText.removeTextChangedListener(textWatcher)
        editText.filters = originalFilters
        editText.showSoftInputOnFocus = originalShowSoftInputOnFocus
        keyboard.onPlateKeyListener = null
        onDispose?.invoke()
    }

    override fun close(): Unit = dispose()
}
