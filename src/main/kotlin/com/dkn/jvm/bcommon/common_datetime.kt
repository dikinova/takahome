package com.dkn.jvm.bcommon

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

fun f_最近N天估算epochms数值(n: Int, offset: Long = 0): List<Triple<String, Long, Long>> {
    /*
    返回顺序为时间的升序。返回开始和结束的区间。
     */
    assert(n > 0)

    val today = LocalDate.now()
    val todaystart = LocalDate.now().atStartOfDay().toEpochMillis()
    val dayms = Duration.ofHours(24).toMillis()

    return (1..n).map { d ->
        val daystr = today.plusDays(-(d - 1).toLong()).format(formatter_date_yyyyMMdd)
        val st = todaystart - (d - 1) * dayms
        val en = st + dayms
        Triple(daystr, st + offset, en + offset)
    }.reversed()

}

fun LocalDateTime.toEpochMillis(zid: ZoneId = ZoneId.systemDefault()): Long {
    val ldt = this
    val epochMillis: Long = ldt
        .atZone(zid)
        .toInstant()
        .toEpochMilli()
    return epochMillis
}