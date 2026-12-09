package com.takahome.server.p30service.jobs

import com.dkn.common.acommon.AT_fail
import com.dkn.common.acommon.log_info
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT2_record_start_log_thread
import com.dkn.jvm.ytbtool.download.cmdRunnerDefault
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.jcommon.loadResourceAsStr
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.pgsql.profileValue
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.jobs.inMillis
import com.takahome.server.p33download.jobs.inSeconds
import com.takahome.server.p33download.starter.app_timer_scheduler_fast
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import com.takahome.server.p33download.starter.app_timer_scheduler_veryslow
import com.takahome.server.p33download.ytdlp.YtDlpVersion
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

fun main_common_jobs() {

    val timerFast = app_timer_scheduler_fast
    val timerSlow = app_timer_scheduler_slow
    val timerVerySlow = app_timer_scheduler_veryslow

    L启动打印record_cnt的线程@ run {
        val wait_dur = if (app_is_prod) 3.minutes else 33.seconds
        AT2_record_start_log_thread(
            logeb = appLogger.atDebug(),
            wait_ms = wait_dur.inMillis,
            prefix = "STT"
        )
        appLogger.atInfo().log("start99509 record thread")
    }


    fc_L_calculate_index_video_dir()

    fc_L_write_report_file(timerFast)

    fc_L_clean_dirs(timerVerySlow)

    fc_L_clean_video_data_html_files(timerVerySlow)


    fc_L_ytdlp_version()


    fun fcheckHttpProxy(){
        //    curl --connect-timeout 10 --max-time 60 https://example.com

    }


}


fun fc_L_calculate_index_video_dir() {

    fun job() {
        val inst = appEnvInstance
        val fishstr = loadResourceAsStr("script/tools.fish")
        val fishFile = File(appDirLayout.work_tmp_tmp_dir, "tools.fish")
        fishFile.writeText(fishstr)

        val videoDir = appDirLayout.app_index_video_dir

        val cmd = """
           
fish -c 'source $fishFile; file_type_stat $videoDir '            
            
        """.trimIndent()

        val tfile = File(appDirLayout.app_index_publicInfo_dir, "$inst-index_video_info.txt")
        val pr = cmdRunnerDefault.run_process_b(cmd).drop_on_failure() ?: AT_fail("err61217")
        tfile.writeText(pr.stdout)

    }

    val period = profileValue(1.hours, 3.minutes)
    val timerVerySlow = app_timer_scheduler_veryslow
    timerVerySlow.scheduleWithFixedDelay(
        catchAllRunnable {
            AT2.recordCallback(keybase = TakaServerLogEvent.v2255_CalIndexVideo) {
                job()
            }
        },
        period.inSeconds, period.inSeconds * 12, TimeUnit.SECONDS

    )

}


fun fc_L_ytdlp_version() {

    fun job() {
        val ytdVersion = YtDlpVersion.ytdlpLatestVersionFromGithub(appPara.http_proxy).getOrNull()
        if (ytdVersion == null) {
            log_info("warn61300 ytb version fetch failed.")
            AT2.recordCnt(TakaServerLogEvent.v2336_YtdlpVersionErr).log_info()
        } else {
            appCtx.state.ytdlp_latest_version = ytdVersion
        }
    }

    val period = profileValue(1.hours, 3.minutes)
    val timerFast = app_timer_scheduler_fast
    timerFast.scheduleWithFixedDelay(
        catchAllRunnable {
            job()
        },

        3.minutes.inSeconds, period.inSeconds, TimeUnit.SECONDS

    )

}
