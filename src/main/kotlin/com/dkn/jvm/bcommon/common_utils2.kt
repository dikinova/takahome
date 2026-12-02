package com.dkn.jvm.bcommon

import java.time.Duration
import java.time.LocalDate
import java.time.format.DateTimeFormatter

val date2000_0101 = LocalDate.of(2000, 1, 1)
fun str_to_dayn_from2000(s: String): Int? {
    /*
    原理是
    输入 20250925 返回从2000-1-1开始的日期的天数。

     */
//    assert(s.length == demo_date_str_a.length)
    try {
        val ddate = LocalDate.parse(s.take(demo_date_str_a.length), formatter_date_yyyyMMdd)
        val nday = Duration.between(date2000_0101.atStartOfDay(), ddate.atStartOfDay())
            .toDays()
        return nday.toInt()

    } catch (t: Throwable) {
        return null
    }

}

val formatter_date_yyyyMMdd = DateTimeFormatter.ofPattern("yyyyMMdd")

val demo_date_str_a = "20250801"


