package com.takahome.server.p33download.jobs

//import com.takahome.server.p33download.service.writeExcdDir
import com.dkn.jvm.dcommon.AT2
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.pgsql.f_L_Database
import com.takahome.server.p30service.pgsql.profileValue
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.msg.f_msg_write_ReportAll
import com.takahome.server.p33download.service.jobExcdStart
import com.takahome.server.p33download.starter.app_timer_scheduler_fast
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import com.takahome.server.p33download.starter.app_timer_scheduler_veryslow
import com.takahome.server.p33download.ytdlp.video.fgen_small_mp4
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.minutes

fun main_downloader_jobs(
) {

    /*
    ScheduledExecutorService中 scheduleAtFixedRate其中的任务 如何统一记录其中抛出的异常到日志中
    根据 Java 官方文档，scheduleAtFixedRate 的行为是：

If any execution of the task encounters an exception, subsequent executions are suppressed.

一旦任务抛出异常，后续的执行会被抑制（停止）。
     */
    val fast= app_timer_scheduler_fast

    f_L_Database()

    f_L_cal_video_download_info(hourHis, dayHis, fast)

    L每天1h自动写入yid集合到msg目录@ run {
        val slow = app_timer_scheduler_slow
        val period = profileValue(66.minutes)
        slow.scheduleWithFixedDelay(
            {
                AT2.recordCallback(keybase = TakaServerLogEvent.v2255_WriteReportAll) {
                    f_msg_write_ReportAll()

                }
            },
            period.inSeconds / 5, period.inSeconds, TimeUnit.SECONDS
        )
    }

    f_L_copy_logs_to_dir()



    f_L_print_memory_info(fast)


    f_L_refresh_today_download()




    jobExcdStart()




    if (false) {
        f_L_copy_report_dir()
    }

    L周期生成SaveDir_r480视频@ if (false) {
        val period = profileValue(30.minutes, 1.minutes)
        val exec = app_timer_scheduler_veryslow
        exec.scheduleWithFixedDelay(
            catchAllRunnable {
                fgen_small_mp4(appDirLayout.work_save_dir)
            },
            period.inSeconds / 3, period.inSeconds, TimeUnit.SECONDS
        )
    }


}
