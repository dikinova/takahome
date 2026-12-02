package com.takahome.server.p33download.zetc

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.thread_sleep
import com.takahome.server.p33download.jobs.inMillis
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

fun sleep_download_with_msg(dur: Duration, msg: String) {
    val endTime = AtSys_now_ms + dur.inMillis
    while (true) {
        val now = AtSys_now_ms
        if (now >= endTime) {
            break
        } else {
            appLogger.info("step82008 download thread sleeping. remaining:${(endTime - now).milliseconds} msg:$msg")
            thread_sleep(5.minutes)
        }
    }
}