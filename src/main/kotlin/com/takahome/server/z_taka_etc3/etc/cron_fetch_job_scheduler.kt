package com.takahome.server.z_taka_etc3.etc

import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.dcommon.AT3
import com.dkn.z_taka_etc1.p42etc.old.prod_mode
import com.takahome.server.p33download.service.cron_searchV100_job_duration_conf
import org.quartz.CronScheduleBuilder
import org.quartz.ScheduleBuilder
import org.quartz.SimpleScheduleBuilder
import org.quartz.Trigger

fun cron_fetch_job_scheduler(): ScheduleBuilder<out Trigger> {

    fun f_simple_repeat(): SimpleScheduleBuilder {
        return SimpleScheduleBuilder.simpleSchedule()
            .withIntervalInSeconds(
                cron_searchV100_job_duration_conf().toSeconds().toInt()
            )
            .repeatForever()
    }

    if (app_is_prod) {
        when (prod_mode) {
            1 -> {
                //  0:10 正式发出信号。实际的运行时间比这个肯定晚，取决于main的运行情况。
                return CronScheduleBuilder.dailyAtHourAndMinute(0, 10)
            }

            2 -> {
                //较高的频率保证每次mjob都会运行fetch-job
                //用来调试prod profile
                return f_simple_repeat()
            }

            else -> AT3.never()
        }
    } else {
        return f_simple_repeat()
    }
}