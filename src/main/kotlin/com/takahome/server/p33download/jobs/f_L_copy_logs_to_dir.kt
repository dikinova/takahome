package com.takahome.server.p33download.jobs

import com.dkn.jvm.bcommon.delete_finally
import com.dkn.jvm.bcommon.etc.file_count_lines
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.bcommon.tmp_file
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.listFilesAsSequence
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.etc.app_work_log_dir
import com.takahome.server.p30service.etc.app_work_report_dir
import com.takahome.server.p30service.pgsql.profileValue
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import org.apache.commons.io.FileUtils
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.minutes

fun f_L_copy_logs_to_dir() {

    val timerSlow = app_timer_scheduler_slow
    val period = profileValue(5.minutes, 1.minutes)

    fun f_job_copy_logfiles() {
        runCatching {
            log2_debug("step16256 log dir: ${app_work_log_dir.absolutePath}")
            val suffix = listOf(".debug.log", ".info.log", ".warn.log", ".werr.log")
            app_work_log_dir
                .listFilesAsSequence()
                .filter { f ->
                    suffix.any { k -> f.name.endsWith(k) }
                }
                .forEach { srcFile ->
                    val lnCnt = file_count_lines(srcFile)
                    val LastLine = 1000 * 5
                    tmp_file().delete_finally { tmpf ->
                        tmpf.bufferedWriter(Charsets.UTF_8).use { wr ->
                            srcFile.useLines { seqlns ->
                                seqlns.forEachIndexed { idx, ln ->
                                    val ln = if (idx < lnCnt - LastLine) null else ln
                                    if (ln != null) {
                                        wr.write(ln)
                                        wr.write("\n")
                                    }
                                }
                            }
                        }

                        val video_tmp_log = File(appDirLayout.ytb_video_tmp_dir, "log").makedirsIfNotExist()
                        val destDirs = listOf(
                            app_work_report_dir(),
                            video_tmp_log
                        )
                        destDirs.forEach { destdir ->
                            val nfile = File(
                                destdir,
                                """${appCtx.envInstance}-${srcFile.nameWithoutExtension}.txt"""
                            )
                            FileUtils.copyFile(tmpf, nfile, false)
                            log2_debug("step39005 copy file $nfile")
                        }

                    }
                }
        }
    }

    // 初始延迟 0 秒，每隔 10 分钟执行一次
    timerSlow.scheduleAtFixedRate(
        catchAllRunnable {
            AT2.recordCallback(keybase = TakaServerLogEvent.v2255_CopyLogFile) {
                f_job_copy_logfiles()

            }
        },
        period.inSeconds, period.inSeconds, TimeUnit.SECONDS
    )


}