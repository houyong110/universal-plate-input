package io.github.plateinput

public data class PlateInputOptions(
    val initialType: PlateType = PlateType.AUTO,
    val enabledTypes: Set<PlateType> = PlateType.entries.toSet(),
    val dismissOnDone: Boolean = true,
    val hideOnFocusLoss: Boolean = true,
    val validateOnDone: Boolean = true,
    val style: PlateKeyboardStyle = PlateKeyboardStyle(),
    val onDone: ((PlateValidation) -> Unit)? = null,
    val onTypeChanged: ((PlateType) -> Unit)? = null,
)
