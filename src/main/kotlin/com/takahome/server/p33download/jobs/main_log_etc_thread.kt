@file:OptIn(ExperimentalAtomicApi::class, InternalAPI::class)

package com.takahome.server.p33download.jobs

import com.dkn.common.acommon.printLines
import com.dkn.jvm.ccommon.WTS_
//import com.takahome.p235parser.solr.*
import com.takahome.server.jcommon.TakaServerLogEvent
import io.ktor.utils.io.*
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration


class VHourSnap(val ms: Long, val key: String, val v: Long)
data class VDayStatus(val daystr: String, val key: String, val v: Long) {
    fun to_simplestr(): String {
        return "daystr:$daystr key:$key v:${v.WTS_}"
    }
}

val DownVideoKeys = listOf(
    TakaServerLogEvent.v2130_DownVideoOk,
    TakaServerLogEvent.v2130_DownVideoErr,
    TakaServerLogEvent.v2130_DownVideoOkBytes
)

val dayHis = mutableListOf<VDayStatus>()
val hourHis = mutableListOf<VHourSnap>()

fun get_day_history(n: Int = -1): String {
    val days: List<String> = dayHis.map { it.daystr }.distinct()
        .takeLast(if (n >= 0) n else Int.MAX_VALUE)

    val rs: String = days.map { dstr ->
        val ok =
            dayHis.firstOrNull { it.daystr == dstr && it.key == TakaServerLogEvent.v2130_DownVideoOk.toString() }?.v
                ?: 0
        val err =
            dayHis.firstOrNull { it.daystr == dstr && it.key == TakaServerLogEvent.v2130_DownVideoErr.toString() }?.v
                ?: 0
        val bytes =
            dayHis.firstOrNull { it.daystr == dstr && it.key == TakaServerLogEvent.v2130_DownVideoOkBytes.toString() }?.v
                ?: 0

        val r = "$dstr " +
                "ok:${ok.WTS_} " +
                "err:${err.WTS_} " +
                "bytes:${bytes.WTS_}"
        r
    }.printLines()

    return rs.trim()//dayHis.map { it.to_simplestr() }.printLines()
}


inline val Duration.inMillis get() = this.inWholeMilliseconds
inline val Duration.inSeconds get() = this.inWholeSeconds