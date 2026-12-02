@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p35parser.etc.etc03

import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.concurrent.atomics.ExperimentalAtomicApi


fun f_time_TodayZero_EpochMillis(): Long {
    /*
    for example, 2026-01-01T00:00:00
     */
    val zone = ZoneId.systemDefault() // 或 ZoneId.of("Asia/Shanghai")
    val epochMs: Long = ZonedDateTime.now(zone)
        .toLocalDate()
        .atStartOfDay(zone)
        .toInstant()
        .toEpochMilli()
    return epochMs
}