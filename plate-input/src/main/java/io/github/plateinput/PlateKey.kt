package io.github.plateinput

public sealed interface PlateKey {
    public data class Character(val value: String) : PlateKey
    public data object Delete : PlateKey
    public data object Done : PlateKey
    public data object SwitchType : PlateKey
}
