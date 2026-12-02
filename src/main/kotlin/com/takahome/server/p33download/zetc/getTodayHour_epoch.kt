package com.takahome.server.p33download.zetc

import java.time.LocalDate
import java.time.ZoneId

fun getTodayHour_epoch(hour: Int): Long {
    /*
    如果输入hour=14 则返回今日14点的epoch毫秒值。

     */
    // 获取系统默认时区
    val zoneId = ZoneId.systemDefault()

    // 获取当前日期，然后设置时间为 3:00:00
    val today3AM = LocalDate.now()
        .atTime(hour, 0, 0)  // 时:分:秒
        .atZone(zoneId)

    // 返回 epoch 毫秒数（秒数用 epochSecond）
    return today3AM.toInstant().toEpochMilli()
}