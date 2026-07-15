package io.github.plateinput

/** Position-aware keyboard engine. It contains no Android dependencies and is unit-testable. */
public object PlateKeyboardLayout {
    private val digits = ('0'..'9').map(Char::toString)
    private val letters = PlateValidator.LETTERS.map(Char::toString)
    private val alphaNumeric = digits + letters
    private val provinces = PlateValidator.PROVINCES.map(Char::toString)

    @JvmStatic
    public fun keysFor(type: PlateType, value: CharSequence, selection: Int = value.length): List<PlateKey> {
        val text = PlateValidator.normalize(value)
        val index = selection.coerceIn(0, text.length)
        val values = when (type) {
            PlateType.AUTO -> autoKeys(text, index)
            PlateType.CIVIL_STANDARD -> civilKeys(index, false)
            PlateType.CIVIL_NEW_ENERGY -> newEnergyKeys(index)
            PlateType.HONG_KONG_MACAO -> when (index) {
                0 -> listOf("粤")
                1 -> letters
                6 -> listOf("港", "澳")
                else -> alphaNumeric
            }
            PlateType.POLICE -> when (index) {
                0 -> provinces
                1 -> letters
                6 -> listOf("警")
                else -> alphaNumeric
            }
            PlateType.MILITARY -> if (index < 2) letters else digits
            PlateType.DIPLOMATIC -> when {
                index == 0 && text.firstOrNull()?.isDigit() != true -> listOf("使") + digits
                index == 6 && text.firstOrNull()?.isDigit() == true -> listOf("使")
                else -> digits
            }
            PlateType.CONSULAR -> when (index) {
                0 -> provinces
                1 -> letters
                6 -> listOf("领")
                else -> digits
            }
            PlateType.CIVIL_AVIATION -> when (index) {
                0 -> listOf("民航")
                else -> alphaNumeric
            }
        }
        return values.distinct().map(PlateKey::Character)
    }

    private fun autoKeys(text: String, index: Int): List<String> {
        if (index == 0) return provinces + listOf("使", "民航")
        if (text.startsWith("使")) return digits
        if (text.startsWith("民航")) return alphaNumeric
        if (index == 1) return letters
        if (index == 6) return alphaNumeric + listOf("挂", "学", "警", "港", "澳", "领")
        if (index == 7) return listOf("D", "F")
        return alphaNumeric
    }

    private fun civilKeys(index: Int, includeEnergy: Boolean): List<String> = when (index) {
        0 -> provinces
        1 -> letters
        6 -> alphaNumeric + listOf("挂", "学", "警", "港", "澳") + if (includeEnergy) listOf("D", "F") else emptyList()
        else -> alphaNumeric
    }

    private fun newEnergyKeys(index: Int): List<String> = when (index) {
        0 -> provinces
        1 -> letters
        2 -> alphaNumeric
        7 -> digits + listOf("D", "F")
        else -> alphaNumeric
    }
}
