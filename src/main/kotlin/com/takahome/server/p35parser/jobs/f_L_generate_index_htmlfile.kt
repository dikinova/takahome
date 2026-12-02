package com.takahome.server.p35parser.jobs

import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.web.f_gen_videos_index_first
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.starter.app_timer_scheduler_fast
import java.util.concurrent.TimeUnit

fun generateIndexHtmlfiles() {
    val scheduler_single= app_timer_scheduler_fast
     run {
        scheduler_single.scheduleWithFixedDelay(
            catchAllRunnable {
                f_gen_videos_index_first(appDirLayout.ytb_video)

            },
            11, 11, TimeUnit.MINUTES
        )
    }
}