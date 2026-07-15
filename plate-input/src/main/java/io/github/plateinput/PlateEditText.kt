package io.github.plateinput

import android.content.Context
import android.util.AttributeSet
import android.widget.EditText

/** Drop-in XML field that automatically owns a [PlateInputBinding]. */
public class PlateEditText @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.editTextStyle,
) : EditText(context, attrs, defStyleAttr) {

    public var plateType: PlateType = readPlateType(attrs)
        set(value) {
            field = value
            binding?.setType(value)
        }

    public var binding: PlateInputBinding? = null
        private set

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (binding == null) {
            val activity = context.findActivity()
                ?: error("PlateEditText must be hosted in an Activity context")
            binding = PlateInput.bind(
                activity,
                this,
                PlateInputOptions(initialType = plateType),
            )
        }
    }

    override fun onDetachedFromWindow() {
        binding?.dispose()
        binding = null
        super.onDetachedFromWindow()
    }

    private fun readPlateType(attrs: AttributeSet?): PlateType {
        if (attrs == null) return PlateType.AUTO
        val array = context.obtainStyledAttributes(attrs, R.styleable.PlateEditText)
        return try {
            PlateType.entries.getOrElse(
                array.getInt(R.styleable.PlateEditText_plateType, PlateType.AUTO.ordinal),
            ) { PlateType.AUTO }
        } finally {
            array.recycle()
        }
    }
}
