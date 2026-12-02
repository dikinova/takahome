@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p30service.jobs

import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.etc.DateTimeUtils
import com.dkn.jvm.bcommon.memory.MemoryInfo
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.server.process.CmdRunnerIfc
import com.takahome.server.APPVERSION
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.jcommon.memory.MemoryChecker
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.etc.app_work_report_dir
import com.takahome.server.p30service.pgsql.profileValue
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.jobs.ReportState
import com.takahome.server.p33download.jobs.get_day_history
import com.takahome.server.p33download.jobs.inSeconds
import com.takahome.server.p33download.jobs.prefixLines
import com.takahome.server.p33download.service.app_get_state_info_now
import com.takahome.server.p33download.starter.appState_download_span_end
import com.takahome.server.p33download.starter.appState_download_span_start
import com.takahome.server.p33download.starter.app_timer_scheduler_veryslow
import com.takahome.server.p33download.user_data.app_video_bytes_OneDayDownloadLimit
import java.io.File
import java.time.format.DateTimeFormatter
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

fun fc_L_write_report_file(
    timerFast: ScheduledExecutorService,
//    scheduler_slow: ScheduledExecutorService
) {
    val veryslow = app_timer_scheduler_veryslow

    val inst = appEnvInstance
    val rs = com.takahome.server.p33download.jobs.ReportState.curr
    run {
        fun fprint_disk_usage_info() {
            val cm = CmdRunnerIfc.defaultCmdRunner
            run {
                val cmd = "du ${AppDirLayout.curr._app_dir_taka_} -d2 -h"
                val pr = cm.run_process_b(cmd = cmd)
                rs.du_info = pr.stdout
                rs.du_info_cmd = cmd
            }

            run {
                val cmd = "df -h"
                val pr = cm.run_process_b(cmd = cmd)
                rs.df_info = pr.stdout
                rs.df_info_cmd = cmd
            }

            run {
                val ctt_disk = """
gen:${AT3.dt_datetime_str_logger()}
                    
${rs.du_info_cmd}

${rs.du_info}

${rs.df_info_cmd}

${rs.df_info}                        
                        
                    """.trimIndent().trim()

                //每次执行会将数据写入状态文件
                File(appDirLayout.app_index_publicInfo_dir, "$inst-disk_info.txt")
                    .writeText(ctt_disk)
            }


        }

        val delay = profileValue(11.minutes, 3.minutes)
        val period = 12.hours
        veryslow.scheduleWithFixedDelay(
            catchAllRunnable { fprint_disk_usage_info() },
            delay.inSeconds, period.inSeconds, TimeUnit.SECONDS
        )
    }


    L_write_report_file@ run {

        val update_b_dur = 10.seconds

        var cnt = -1
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

        fun epoch_dtstr(ms: Long): String {
            if (ms == 0L) return ""
            return DateTimeUtils.epochMillisToLocalDateTime(ms).format(formatter)
        }


        fun f_job_write_report(write_log_file: Boolean = false, vararg files: File): String {
            cnt += 1
            val record_info = AT2.recordInfoStr()

            val maxMemory = "maxMemory ${MemoryChecker.printPeakHeapMemory().WTS_}"
            val jminfo = MemoryInfo.jvm_current_memory_info()
            val currMemory = "currMemory ${jminfo.usedMemory.WTS_}"
//            最大内存使用 ${app_ctx.monitor.globalMaxUsedMemory.get().WTS_}

            val ctt_disk = """
${rs.du_info_cmd}

${rs.du_info}

${rs.df_info_cmd}

${rs.df_info}                        
                        
                    """.trimIndent().trim()


            val ctt_a = """
appstate #step79221 created:${AT3.dt_datetime_str_logger()}
State ${app_get_state_info_now()}
Update-Period:$update_b_dur

app-start-time: ${AT3.app_start_time_str}
version: ${APPVERSION}
instance: ${appEnvInstance}

todayDownloaded: ${appCtx.vTodayDownloaded.WTS_}
todayLimit ${app_video_bytes_OneDayDownloadLimit.WTS_}

${get_day_history(n = 5).trim()}

$record_info

${get_day_history(n = 30).trim()}

$maxMemory
$currMemory

download_span_start:   ${epoch_dtstr(appState_download_span_start.load())}
download_span_end:     ${epoch_dtstr(appState_download_span_end.load())}


""".trimIndent().trim()

            val ctt_all = """
$ctt_a

$ctt_disk
                
--                
                
            """.trimIndent()

            if (write_log_file) {
                val logeb = if (write_log_file && cnt % 1 == 0) appLogger.atInfo() else appLogger.atTrace()
                logeb.log("step38576 report info\n${ctt_a.prefixLines(_root_ide_package_.com.takahome.server.p33download.jobs.PRE_State)}")
            }
            files.forEach { it.writeText(ctt_all) }
            return ctt_all

        }

        val inst = appCtx.envInstance
        val update_a_dur = profileValue(3.minutes, 1.minutes)
        // 初始延迟 0 秒，每隔 10 分钟执行一次
        timerFast.scheduleWithFixedDelay(
            catchAllRunnable {
                val af = File(app_work_report_dir(), "${inst}-report.txt")
                f_job_write_report(write_log_file = true, af)
            },
            60 * 1, update_a_dur.inSeconds, TimeUnit.SECONDS
        )

        timerFast.scheduleWithFixedDelay(
            catchAllRunnable {
                AT2.recordCnt(
                    TakaServerLogEvent.v2030_StateWriteBegin,
                    msg = AT3.dt_datetime_str_logger()
                )
                val bf = File(appDirLayout.app_index_publicInfo_dir, "$inst-state.txt")

                val ctt = f_job_write_report(write_log_file = false, bf)
                //所以 大概是10s的周期对数据进行更新。
                ReportState.curr.report_ctt = ctt

                AT2.recordCnt(TakaServerLogEvent.v2030_StateWriteEnd, msg = AT3.dt_datetime_str_logger())

            },
            update_b_dur.inSeconds, update_b_dur.inSeconds, TimeUnit.SECONDS
        )
    }
}