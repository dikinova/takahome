package com.takahome.server.p33download.jobs

import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.memory.MemoryInfo
import com.dkn.jvm.ccommon.WTS_
import com.takahome.server.p30service.pgsql.profileValue
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.user_data.app_video_bytes_OneDayDownloadLimit
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.minutes

fun f_L_print_memory_info(scheduler_single: ScheduledExecutorService) {
     run {
        /*
        每1分钟在debug中打印一次内存占用情况 因为过于粗略 基本上没什么用处了。
         */
        val period = profileValue(1.minutes, 1.minutes)
        val BASE = 10

        var cnt = 0L
        scheduler_single.scheduleAtFixedRate(
            catchAllRunnable {
                /*
                应该统计最大值。每10秒钟统计一次？
                 */
                val jminfo = MemoryInfo.jvm_current_memory_info()
                val logeb = if (cnt % BASE == 0L) appLogger.atInfo() else appLogger.atDebug()
                logeb.log("step60366 memory usage ${jminfo.to_simplestr()}")

                logeb.log(
                    "step21459 " +
                            "vTodayDownloaded:${appCtx.vTodayDownloaded.WTS_} " +
                            "all_today_limit:${app_video_bytes_OneDayDownloadLimit.WTS_} "
                )

                cnt += 1
            }, period.inSeconds, period.inSeconds, TimeUnit.SECONDS
        )

        /*
        使用协程
        每秒调用一次 jvm_memory_info函数 统计一次内存占用信息。存储在内存数组中。
        每5分钟报告一次 5分钟期间的最大内存占用数值。
        并用一个全局变量，记录运行期间最大的usedMemory数值信息

         */


    }
}