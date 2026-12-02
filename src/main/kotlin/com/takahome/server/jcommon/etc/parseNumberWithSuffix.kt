package com.takahome.server.jcommon.etc

import java.math.BigDecimal

/*


parseNumberWithSuffix("0.5G")  // 500000000
parseNumberWithSuffix("1.5M")  // 1500000
parseNumberWithSuffix("2.5k")  // 2500



 */
private fun _parseNumberWithSuffix(text: String): Long {
    val s = text.trim()

    val regex = Regex("""([+-]?\d+(?:\.\d+)?)\s*([kKmMgG]?)""")
    val match = regex.matchEntire(s)
        ?: throw IllegalArgumentException("err70186 Invalid number: $text")

    val number = BigDecimal(match.groupValues[1])

    val multiplier = when (match.groupValues[2].lowercase()) {
        "" -> BigDecimal.ONE
        "k" -> BigDecimal.valueOf(1_000)
        "m" -> BigDecimal.valueOf(1_000_000)
        "g" -> BigDecimal.valueOf(1_000_000_000)
        else -> error("err26399 Unsupported suffix")
    }

    return number.multiply(multiplier).longValueExact()
}

fun String.parseNumberWithSuffix() = _parseNumberWithSuffix(this)