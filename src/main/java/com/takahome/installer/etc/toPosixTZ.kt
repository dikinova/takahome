package com.takahome.installer.etc
import java.math.BigDecimal
import java.math.RoundingMode



/*

例如，你希望配置为北京时间（UTC+8）：
export TZ=UTC-8

用数字表示时区的偏移。比如，北京在东经8区，输入8. 古巴在西经5区，输入-5.



 */

/**
 * 将用户输入的 UTC 偏移量转换为 POSIX TZ 格式。
 *
 * 输入正数表示 UTC+偏移量。
 * 输入负数表示 UTC-偏移量。
 *
 * 例如：
 *  8     -> UTC-8
 * -5     -> UTC+5
 *  5.5   -> UTC-5:30
 *  5.75  -> UTC-5:45
 */
fun toPosixTZ(offset: String): String {
    val value = offset.trim().toBigDecimalOrNull()
        ?: throw IllegalArgumentException("Invalid timezone offset: $offset")

    // POSIX TZ 最大偏移量限制为 24 小时
    require(value.abs() <= BigDecimal("24")) {
        "Timezone offset must be between -24 and 24"
    }

    // 转换为分钟，要求精确到分钟
    val totalMinutes = value.abs()
        .multiply(BigDecimal("60"))
        .setScale(0, RoundingMode.UNNECESSARY)
        .intValueExact()

    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    if (totalMinutes == 0) return "UTC"

    // POSIX TZ 的符号与通常 UTC 偏移方向相反
    val sign = if (value.signum() > 0) "-" else "+"

    return buildString {
        append("UTC")
        append(sign)
        append(hours)

        if (minutes != 0) {
            append(":")
            append(minutes.toString().padStart(2, '0'))
        }
    }
}

fun main() {
    val offsets = listOf(
        "0",
        "8",
        "9",
        "-8",
        "5.5",
        "5.75",
        "-3.5",
        "9.5"
    )

    offsets.forEach {
        println("$it -> ${toPosixTZ(it)}")
    }
}
