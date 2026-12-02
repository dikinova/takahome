@file:OptIn(InternalAPI::class)

package com.takahome.server.p35parser.jobs

import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.jobs.inSeconds
import com.takahome.server.p33download.repo.ytb_generate_t100_sfijszip_files_heavy
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import io.ktor.utils.io.*
import io.ktor.utils.io.locks.*
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

fun generateEtcdirFiles() {
    /*
    io速度很慢 非常占用时间 必须在单独线程中运行
     */
    if (!appPara.dev_para_write_sfijfiles) {
        return
    }

    return

    val dur1 = 66.minutes
    val dur2 = 6.hours
    app_timer_scheduler_slow.scheduleWithFixedDelay(
        catchAllRunnable {
            appCtx.READ_FileSystem_HEAVY.withLock {
                ytb_generate_t100_sfijszip_files_heavy()
//                    ytb_generate_t110_sfijszip_files()
            }
        },
        dur1.inSeconds, dur2.inSeconds, TimeUnit.SECONDS
    )
}