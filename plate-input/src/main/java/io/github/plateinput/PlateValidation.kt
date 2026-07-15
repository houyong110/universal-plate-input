package io.github.plateinput

public enum class PlateValidationState {
    EMPTY,
    INCOMPLETE,
    VALID,
    INVALID,
}

public data class PlateValidation(
    val normalized: String,
    val state: PlateValidationState,
    val detectedType: PlateType? = null,
    val message: String? = null,
) {
    public val isValid: Boolean get() = state == PlateValidationState.VALID
}
