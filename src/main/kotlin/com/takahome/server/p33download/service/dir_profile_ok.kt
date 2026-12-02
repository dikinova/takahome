package com.takahome.server.p33download.service

import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.dcommon.AT3
import com.dkn.z_taka_etc1.p42etc.old.prod_mode
import com.takahome.server.APPTITLE
import java.time.Duration
import kotlin.time.Duration.Companion.minutes


fun app_main_job_duration_循环等待时间(): kotlin.time.Duration {
    return if (app_is_prod) 5.minutes else 1.minutes
}

val app_download_direct_url_time_limit: Duration by lazy {
    val minutes = if (app_is_prod) 60 * 6.0 else 9
    Duration.ofMinutes(minutes.toLong())
}


fun cron_searchV100_job_duration_conf(): Duration {
    return when {
        app_is_prod && prod_mode == 1 -> Duration.ofHours(24)
        //这个周期并不是实际发生的数值。因为总是在mjob中运行的，所以实际上不会高于mjob的频率的。
        //这个值仅仅是影响计算下载量的上限值。可以保持小于mjob的周期，比如设置为60分钟，也可以设置为24h
        app_is_prod && prod_mode == 2 -> Duration.ofHours(24)
        !app_is_prod -> Duration.ofHours(1)
        else -> AT3.never()
    }

}

val app_title_lower by lazy { APPTITLE.lowercase() }

//val app_title_upper by lazy { APPTITLE.uppercase() }
//val app_title_header4 by lazy { app_title_lower.take(4) }

