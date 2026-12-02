@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.jobs

import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.dcommon.AT2
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.etc.f_cal_TodayDownloaded
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.starter.appState_download_span_start
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import com.takahome.server.p35parser.etc.etc03.f_time_TodayZero_EpochMillis
import java.util.concurrent.TimeUnit
import kotlin.concurrent.atomics.ExperimentalAtomicApi

fun f_L_refresh_today_download() {
    val slow = app_timer_scheduler_slow
    run {
        slow.scheduleWithFixedDelay(
            catchAllRunnable {

                AT2.recordCallback(keybase = TakaServerLogEvent.v2255_RefreshDownloaded) {


                    val rs = appCtx.repo_service_base
                    run {
                        val tdc = f_cal_TodayDownloaded(
                            todayStart = f_time_TodayZero_EpochMillis()
                        )
                        rs.todayDownload.store(tdc)
                    }

                    if (appState_download_span_start.load() > 0) {
                        val tdc = f_cal_TodayDownloaded(
                            todayStart = appState_download_span_start.load()
                        )
                        rs.thisSpanDownload.store(tdc)
                    }

                    val logeb = if (false) appLogger.atInfo() else appLogger.atDebug()
                    logeb.log("step69712 reposervice refresh")
                }


            },
            10, 10, TimeUnit.MINUTES
        )
    }
}