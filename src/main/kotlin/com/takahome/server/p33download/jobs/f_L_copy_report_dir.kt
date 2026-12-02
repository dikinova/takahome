package com.takahome.server.p33download.jobs

import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.server.process.CmdRunnerIfc
import com.takahome.server.p30service.etc.app_work_report_dir
import com.takahome.server.p30service.etc.work_dir
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import java.io.File
import java.util.concurrent.TimeUnit

fun f_L_copy_report_dir() {
    val timerSlow= app_timer_scheduler_slow
     run {
        /*
            rsync -rt /path/to/report-dir report-dir/days/20260401 --exclude='days/'
        */
        val inst = appCtx.envInstance
        fun backup_report_dir() {
            val report_dir = app_work_report_dir()
            val cm = CmdRunnerIfc.defaultCmdRunner
            run {

                val daystr = AT3.dt_datetime_str_logger(precision = "d", noColon = true)
                val ddir = File(app_work_report_dir(), "days/$daystr")
                    .makedirsIfNotExist()

                val cmd = """ rsync -rtv $report_dir/ $ddir --exclude='days/' """.trim()
                cm.run_process_b(cmd = cmd)
            }

            fun copy_to_report_backup() {
                val bkdirs = File(work_dir(), "report_backup").makedirsIfNotExist()
                    .listFilesAsList()
                bkdirs.forEach { ddir ->
                    val cmd = """ rsync -rtv $report_dir/ $ddir """.trim()
                    cm.run_process_b(cmd = cmd)
                }
            }

            copy_to_report_backup()

            fun copy_to_log_backup() {
                val ddir = File(work_dir(), "log_backup/$inst").makedirsIfNotExist()
                if (ddir.exists() && ddir.isDirectory) {
                    val logdir = File(work_dir(), "log")
                    val cmd = """ rsync -rtv --delete $logdir/ $ddir """.trim()
                    cm.run_process_b(cmd = cmd)
                }
            }

            copy_to_log_backup()


        }

        // 初始延迟 0 秒，每隔 10 分钟执行一次
        if (appPara.dev_para_main_node) {
            timerSlow.scheduleWithFixedDelay(
                catchAllRunnable { backup_report_dir() },
                22, 22, TimeUnit.MINUTES
            )
        }
    }
}