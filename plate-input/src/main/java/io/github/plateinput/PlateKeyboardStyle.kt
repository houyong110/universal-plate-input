package io.github.plateinput

import android.graphics.Color

public data class PlateKeyboardStyle(
    val keyboardBackgroundColor: Int = Color.rgb(226, 232, 240),
    val keyBackgroundColor: Int = Color.WHITE,
    val specialKeyBackgroundColor: Int = Color.rgb(203, 213, 225),
    val doneKeyBackgroundColor: Int = Color.rgb(37, 99, 235),
    val keyTextColor: Int = Color.rgb(15, 23, 42),
    val doneKeyTextColor: Int = Color.WHITE,
    val cornerRadiusDp: Float = 6f,
    val keySpacingDp: Float = 3f,
    val keyHeightDp: Float = 44f,
    val showTypeKey: Boolean = true,
)
