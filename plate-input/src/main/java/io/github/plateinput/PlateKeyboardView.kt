package io.github.plateinput

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import androidx.core.graphics.ColorUtils

public fun interface OnPlateKeyListener {
    public fun onKey(key: PlateKey)
}

/** A native Android View keyboard that renders keys from [PlateKeyboardLayout]. */
public class PlateKeyboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {

    public var plateType: PlateType = PlateType.AUTO
        set(value) {
            field = value
            render()
        }

    public var value: String = ""
        private set

    public var selection: Int = 0
        private set

    public var onPlateKeyListener: OnPlateKeyListener? = null

    public var style: PlateKeyboardStyle = readStyle(attrs)
        set(value) {
            field = value
            render()
        }

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        contentDescription = context.getString(R.string.plate_keyboard_description)
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        render()
    }

    public fun updateInput(value: CharSequence, selection: Int = value.length) {
        this.value = PlateValidator.normalize(value)
        this.selection = selection.coerceIn(0, this.value.length)
        render()
    }

    private fun render() {
        removeAllViews()
        setBackgroundColor(style.keyboardBackgroundColor)
        val padding = style.keySpacingDp.dp()
        setPadding(padding, padding, padding, padding)

        PlateKeyboardLayout.keysFor(plateType, value, selection)
            .chunked(10)
            .forEach(::addCharacterRow)
        addActionRow()
    }

    private fun addCharacterRow(keys: List<PlateKey>) {
        val row = newRow()
        keys.forEach { key ->
            val character = key as PlateKey.Character
            row.addView(newButton(character.value, false) { dispatch(key) }, weightedParams())
        }
        repeat(10 - keys.size) {
            row.addView(View(context), weightedParams())
        }
        addView(row, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    private fun addActionRow() {
        val row = newRow()
        if (style.showTypeKey) {
            row.addView(
                newButton(plateType.displayName, true) { dispatch(PlateKey.SwitchType) }.apply {
                    contentDescription = context.getString(
                        R.string.plate_key_switch_type,
                        plateType.displayName,
                    )
                },
                weightedParams(2.2f),
            )
        }
        row.addView(
            newButton("⌫", true) { dispatch(PlateKey.Delete) }.apply {
                contentDescription = context.getString(R.string.plate_key_delete)
            },
            weightedParams(1.4f),
        )
        row.addView(
            newButton(context.getString(R.string.plate_key_done), true, done = true) {
                dispatch(PlateKey.Done)
            },
            weightedParams(2f),
        )
        addView(row, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    private fun newRow(): LinearLayout = LinearLayout(context).apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
    }

    private fun newButton(
        label: String,
        special: Boolean,
        done: Boolean = false,
        onClick: () -> Unit,
    ): Button = Button(context).apply {
        text = label
        isAllCaps = false
        gravity = Gravity.CENTER
        textSize = if (label.length > 4) 12f else 16f
        minWidth = 0
        minimumWidth = 0
        minHeight = 0
        minimumHeight = 0
        setPadding(0, 0, 0, 0)
        setTextColor(if (done) style.doneKeyTextColor else style.keyTextColor)
        val color = when {
            done -> style.doneKeyBackgroundColor
            special -> style.specialKeyBackgroundColor
            else -> style.keyBackgroundColor
        }
        background = keyBackground(color)
        setOnClickListener { onClick() }
    }

    private fun weightedParams(weight: Float = 1f): LinearLayout.LayoutParams {
        val margin = style.keySpacingDp.dp()
        return LinearLayout.LayoutParams(0, style.keyHeightDp.dp(), weight).apply {
            setMargins(margin, margin, margin, margin)
        }
    }

    private fun keyBackground(color: Int): StateListDrawable {
        fun shape(fill: Int) = GradientDrawable().apply {
            setColor(fill)
            cornerRadius = style.cornerRadiusDp.dp().toFloat()
        }
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), shape(ColorUtils.blendARGB(color, 0xFF000000.toInt(), 0.12f)))
            addState(intArrayOf(), shape(color))
        }
    }

    private fun dispatch(key: PlateKey) {
        performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
        onPlateKeyListener?.onKey(key)
    }

    private fun readStyle(attrs: AttributeSet?): PlateKeyboardStyle {
        if (attrs == null) return PlateKeyboardStyle()
        val defaults = PlateKeyboardStyle()
        val array = context.obtainStyledAttributes(attrs, R.styleable.PlateKeyboardView)
        return try {
            PlateKeyboardStyle(
                keyboardBackgroundColor = array.getColor(
                    R.styleable.PlateKeyboardView_plateKeyboardBackgroundColor,
                    defaults.keyboardBackgroundColor,
                ),
                keyBackgroundColor = array.getColor(
                    R.styleable.PlateKeyboardView_plateKeyBackgroundColor,
                    defaults.keyBackgroundColor,
                ),
                specialKeyBackgroundColor = array.getColor(
                    R.styleable.PlateKeyboardView_plateSpecialKeyBackgroundColor,
                    defaults.specialKeyBackgroundColor,
                ),
                doneKeyBackgroundColor = array.getColor(
                    R.styleable.PlateKeyboardView_plateDoneKeyBackgroundColor,
                    defaults.doneKeyBackgroundColor,
                ),
                keyTextColor = array.getColor(
                    R.styleable.PlateKeyboardView_plateKeyTextColor,
                    defaults.keyTextColor,
                ),
                cornerRadiusDp = array.getDimension(
                    R.styleable.PlateKeyboardView_plateKeyCornerRadius,
                    defaults.cornerRadiusDp.dp().toFloat(),
                ) / resources.displayMetrics.density,
                keySpacingDp = array.getDimension(
                    R.styleable.PlateKeyboardView_plateKeySpacing,
                    defaults.keySpacingDp.dp().toFloat(),
                ) / resources.displayMetrics.density,
                showTypeKey = array.getBoolean(
                    R.styleable.PlateKeyboardView_plateShowTypeKey,
                    defaults.showTypeKey,
                ),
            )
        } finally {
            array.recycle()
        }
    }

    private fun Float.dp(): Int = (this * resources.displayMetrics.density + 0.5f).toInt()
}
