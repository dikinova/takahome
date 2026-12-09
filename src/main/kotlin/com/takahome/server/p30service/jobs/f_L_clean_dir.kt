package com.takahome.server.p30service.jobs

import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.web.etc.cleanDirectoryFiles
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import java.io.File
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

fun f_delete_files(dir: File, dur: Duration) {
    ATAssert(dir.exists() && dir.isDirectory) { "err94796 $dir" }
    val lmt = AT3.fepochMS() - dur.inWholeMilliseconds
    dir.walkTopDown()
        .filter { it.isFile && it.lastModified() < lmt }
        .forEach { it.deleteIgnoreError() }
}


fun fc_L_clean_dirs(timerVerySlow: ScheduledExecutorService) {

    f_L_clean_work_etc_dir(timerVerySlow)

    f_L_clean_log_dva_dir(timerVerySlow)


    val vdays30 = java.time.Duration.ofDays(30)
    LClean_tmp_video_dir@ timerVerySlow.scheduleWithFixedDelay(
        catchAllRunnable {
            cleanDirectoryFiles(
                directory = appDirLayout.work_tmp_video_dir,
                maxFileAge = vdays30,
                maxTotalBytes = appPara.cache_maxbytes_tmp_video,
            )
        },
        11, 60 * 1, TimeUnit.MINUTES
    )

    LClean_tmp_tmp_dir@ timerVerySlow.scheduleWithFixedDelay(
        catchAllRunnable {
            cleanDirectoryFiles(
                directory = appDirLayout.work_tmp_tmp_dir,
                maxFileAge = vdays30,
                maxTotalBytes = appPara.cache_maxbytes_tmp_tmp,
            )
        },
        11, 60 * 1, TimeUnit.MINUTES
    )


    L清空tmp目录@ timerVerySlow.scheduleWithFixedDelay(
        catchAllRunnable {
            cleanDirectoryFiles(
                directory = File(appDirLayout.work_dir, "tmp").makedirsIfNotExist(),
                maxFileAge = vdays30,
            )
        },
        11, 60 * 1, TimeUnit.MINUTES
    )


}


fun f_L_clean_work_etc_dir(timerVerySlow: ScheduledExecutorService) {
     run {
        timerVerySlow.scheduleAtFixedRate(
            catchAllRunnable {
                f_delete_files(
                    appDirLayout.work_etc_dir,
                    72.hours
                )
            },
            6, 60 * 5, TimeUnit.MINUTES
        )
    }
}


fun f_L_clean_log_dva_dir(timerVerySlow: ScheduledExecutorService) {
    timerVerySlow.scheduleAtFixedRate(
        catchAllRunnable {
            val dir = appDirLayout.app_index_etc_dlog_dir
            val dur = 30.days
            f_delete_files(dir, dur)
        },
        11, 60 * 24, TimeUnit.MINUTES
    )
}

fun fc_L_clean_video_data_html_files(scheduler_single: ScheduledExecutorService) {
    scheduler_single.scheduleAtFixedRate(
        catchAllRunnable {
            val dir = appDirLayout.ytb_video_data_html
            val dur = 8.hours
            f_delete_files(dir, dur)
        },
        11, 60 * 8, TimeUnit.MINUTES
    )
}


