package io.github.plateinput.sample

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import io.github.plateinput.PlateInput
import io.github.plateinput.PlateInputOptions
import io.github.plateinput.PlateKeyboardStyle
import io.github.plateinput.PlateValidationState

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24.dp(), 64.dp(), 24.dp(), 320.dp())
        }
        val title = TextView(this).apply {
            text = "通用车牌输入"
            textSize = 26f
            setTextColor(Color.rgb(15, 23, 42))
        }
        val hint = TextView(this).apply {
            text = "支持普通、新能源、港澳、警用、军用、使领馆和民航车牌"
            textSize = 14f
            setTextColor(Color.rgb(71, 85, 105))
            gravity = Gravity.CENTER
        }
        val input = EditText(this).apply {
            this.hint = "请输入车牌号"
            textSize = 22f
            gravity = Gravity.CENTER
            isSingleLine = true
        }
        val validate = Button(this).apply { text = "校验车牌" }

        content.addView(title, matchWrap())
        content.addView(hint, matchWrap().apply { topMargin = 12.dp() })
        content.addView(input, matchWrap().apply { topMargin = 32.dp() })
        content.addView(validate, wrapWrap().apply { topMargin = 20.dp() })
        setContentView(content)

        val binding = PlateInput.bind(
            this,
            input,
            PlateInputOptions(
                style = PlateKeyboardStyle(doneKeyBackgroundColor = Color.rgb(22, 163, 74)),
                onDone = { result ->
                    if (result.state == PlateValidationState.VALID) {
                        Toast.makeText(this, "${result.detectedType?.displayName}：${result.normalized}", Toast.LENGTH_SHORT).show()
                    }
                },
            ),
        )
        validate.setOnClickListener {
            val result = binding.validate()
            Toast.makeText(this, result.message ?: "格式正确：${result.detectedType?.displayName}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun Int.dp(): Int = (this * resources.displayMetrics.density + 0.5f).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    private fun wrapWrap() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
}
