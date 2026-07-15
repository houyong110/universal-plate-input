package io.github.plateinput

import java.util.Locale

/** Pure Kotlin plate normalization, type detection, and validation. */
public object PlateValidator {
    public const val PROVINCES: String = "京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼"
    public const val LETTERS: String = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    public const val ALPHANUMERIC: String = "0123456789ABCDEFGHJKLMNPQRSTUVWXYZ"
    public const val CIVIL_SUFFIXES: String = "挂学警港澳领"

    private val province = "[$PROVINCES]"
    private const val letter = "[A-HJ-NP-Z]"
    private const val alphaNumeric = "[A-HJ-NP-Z0-9]"

    // Keep specific formats before the broader civil pattern for deterministic AUTO detection.
    private val patterns: Map<PlateType, Regex> = linkedMapOf(
        PlateType.CIVIL_NEW_ENERGY to Regex(
            "^$province$letter(?:[DF]$alphaNumeric[0-9]{4}|[0-9]{5}[DF])$",
        ),
        PlateType.HONG_KONG_MACAO to Regex("^粤$letter$alphaNumeric{4}[港澳]$"),
        PlateType.POLICE to Regex("^$province$letter$alphaNumeric{4}警$"),
        PlateType.MILITARY to Regex("^[A-HJ-NP-Z]{2}[0-9]{5}$"),
        PlateType.DIPLOMATIC to Regex("^(?:使[0-9]{6}|[0-9]{6}使)$"),
        PlateType.CONSULAR to Regex("^$province$letter[0-9]{4}领$"),
        PlateType.CIVIL_AVIATION to Regex("^民航$alphaNumeric{5}$"),
        PlateType.CIVIL_STANDARD to Regex("^$province$letter$alphaNumeric{4}[$ALPHANUMERIC$CIVIL_SUFFIXES]$"),
    )

    @JvmStatic
    public fun normalize(value: CharSequence): String = value
        .toString()
        .filterNot(Char::isWhitespace)
        .uppercase(Locale.ROOT)

    @JvmStatic
    public fun detect(value: CharSequence): Set<PlateType> {
        val normalized = normalize(value)
        return patterns.filterValues { it.matches(normalized) }.keys
    }

    @JvmStatic
    @JvmOverloads
    public fun validate(value: CharSequence, type: PlateType = PlateType.AUTO): PlateValidation {
        val normalized = normalize(value)
        if (normalized.isEmpty()) {
            return PlateValidation(normalized, PlateValidationState.EMPTY)
        }
        if (!hasOnlySupportedCharacters(normalized)) {
            return PlateValidation(normalized, PlateValidationState.INVALID, message = "包含不支持的字符")
        }

        val candidates = if (type == PlateType.AUTO) patterns.keys else setOf(type)
        val detected = candidates.firstOrNull { patterns.getValue(it).matches(normalized) }
        if (detected != null) {
            return PlateValidation(normalized, PlateValidationState.VALID, detected)
        }

        val maxLength = candidates.maxOf(PlateType::maxLength)
        val minLength = candidates.minOf { it.expectedLengths.min() }
        val state = if (normalized.length < minLength && isPlausiblePrefix(normalized, candidates)) {
            PlateValidationState.INCOMPLETE
        } else {
            PlateValidationState.INVALID
        }
        val message = when {
            normalized.length > maxLength -> "车牌号码过长"
            state == PlateValidationState.INCOMPLETE -> "车牌号码未输入完整"
            else -> "车牌号码格式不匹配"
        }
        return PlateValidation(normalized, state, message = message)
    }

    private fun hasOnlySupportedCharacters(value: String): Boolean {
        val supported = PROVINCES + ALPHANUMERIC + CIVIL_SUFFIXES + "使民航"
        return value.all(supported::contains)
    }

    private fun isPlausiblePrefix(value: String, candidates: Set<PlateType>): Boolean = candidates.any { type ->
        when (type) {
            PlateType.CIVIL_STANDARD,
            PlateType.CIVIL_NEW_ENERGY,
            PlateType.POLICE,
            PlateType.CONSULAR,
            -> value.firstOrNull()?.let(PROVINCES::contains) == true &&
                (value.length < 2 || value[1] in LETTERS)

            PlateType.HONG_KONG_MACAO -> value.firstOrNull() == '粤' &&
                (value.length < 2 || value[1] in LETTERS)
            PlateType.MILITARY -> value.take(2).all(LETTERS::contains)
            PlateType.DIPLOMATIC -> value.firstOrNull() == '使' || value.all(Char::isDigit)
            PlateType.CIVIL_AVIATION -> "民航".startsWith(value) ||
                (value.startsWith("民航") && value.drop(2).all(ALPHANUMERIC::contains))
            PlateType.AUTO -> false
        }
    }
}
