package com.takahome.server.p33download.user_data

import com.dkn.common.acommon.size_1KB
import com.dkn.common.acommon.size_1MB
import com.dkn.jvm.bcommon.appIsProd
import com.takahome.server.jcommon.etc.parseNumberWithSuffix
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import java.time.LocalDateTime


val app_video_bytes_OneDayDownloadLimit: Long
    get() {
        /*
        包括所有各种形式的下载的总体限制
         */
        return appCtx.appPara.daily_download_quota.parseNumberWithSuffix()
            //系统内置最大的每日下载字节数量的限制
            .coerceAtMost(appPara.sys_para_limit_download_bytes_perday)

    }


fun f_app_cal_download_video_ratelimit_now_此时下载速度限制(): Long {
    /*
    20251016 因为上限设置为15M 下载一些audiobook的时候速度极快 每日下载量很可能突破40GB
            从而也许是因为这个原因导致被google封锁。

    20251019 maxrate=2M 是没有问题的。

     */
    val maxRate: Long = appCtx.appPara.down_max_rate.parseNumberWithSuffix()
        .coerceAtMost(appPara.sys_para_limit_download_rate)
    val minRate: Long = run {
        val v = appCtx.appPara.down_min_rate.parseNumberWithSuffix()
        if (v <= 0L) maxRate else v
    }
    val r = when {
        appIsProd -> {
            val hour = LocalDateTime.now().hour
            val r = when {
                hour in 9..22 && hour % 2 == 0 -> size_1MB * 3.0
                hour in 9..22 && hour % 2 == 1 -> size_1MB * 1.0
                hour in 0..6 -> size_1MB * 6.0
                else -> size_1MB * 2.0
            }.toLong()
            r
        }

        else -> {
            size_1KB * 200
        }
    }

    //限制最高速度 防止速度过高导致被服务端限流。
    return r
        .coerceAtMost(maxRate)
        .coerceAtLeast(minRate)
}


fun para_down100_chanid_lmt(): Int {
//    这个参数 也可以用来在开发调试的时候，手动限制一下数据大小。
    return if (appIsProd) 99 else 3
}


