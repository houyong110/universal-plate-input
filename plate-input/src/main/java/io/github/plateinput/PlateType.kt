package io.github.plateinput

/** Supported Chinese vehicle plate families. */
public enum class PlateType(
    public val displayName: String,
    public val expectedLengths: Set<Int>,
) {
    AUTO("自动识别", setOf(7, 8)),
    CIVIL_STANDARD("普通车牌", setOf(7)),
    CIVIL_NEW_ENERGY("新能源车牌", setOf(8)),
    HONG_KONG_MACAO("港澳入出境", setOf(7)),
    POLICE("警用车牌", setOf(7)),
    MILITARY("军用车牌", setOf(7)),
    DIPLOMATIC("使馆车牌", setOf(7)),
    CONSULAR("领馆车牌", setOf(7)),
    CIVIL_AVIATION("民航车牌", setOf(7));

    public val maxLength: Int get() = expectedLengths.max()
}
