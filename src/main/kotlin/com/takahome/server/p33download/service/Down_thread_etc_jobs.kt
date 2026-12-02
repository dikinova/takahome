@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.service

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT2.Companion.recordGetValue
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import com.takahome.server.p30service.pgsql.toOffsetDateTime
import generated.jooq.tables.references.FSITEM
import java.time.Duration
import kotlin.concurrent.atomics.ExperimentalAtomicApi


fun app_get_state_info_now(): String {
    /*
    如果发生日志错误 不正常
    发生job异常结束 不正常
    最近下载成功的时间 超过24小时 不正常
    在video-start>50的情况下 异常比率高于40% 不正常

     */

    val Err日志异常 = "Err日志异常"
    val ErrJob异常 = "ErrJob异常"
    val ErrDownload = "ErrDownload"
    val ErrHighRatio = "ErrHighRatio"
    val Ok = "ALLOK"

    val v1130StartEvent = recordGetValue(TakaServerLogEvent.v2130_DownVideoBegin)
    val v1132err = recordGetValue(TakaServerLogEvent.v2130_DownVideoErr)
    val h24 = Duration.ofHours(24).toMillis()
    val now = AtSys_now_ms
    //最近24h成功下载视频的数量
    val recent_24h_mp4 = run {
        val dsl = PgSqlRepoIfc.curr.curr_dsl()
        val r = dsl.fetchCount(
            FSITEM,
            FSITEM.EXT.eq(ext_mp4)
                .and(FSITEM.MTIME.lt((now - h24).toOffsetDateTime()))
        )
        r
//        app_ctx.repo_service_base.core_mp4s_sfi(0)
//            .filter { it.mtime >= now - h24 }
//            .count()
    }

    val r = when {
        v1130StartEvent > 50 && v1132err.toDouble() / v1130StartEvent > 0.5 -> {
            ErrHighRatio
        }

        v1130StartEvent > 30 && recent_24h_mp4 < 10 -> {
            //为什么是>30 因为可能有某些测试用的下载是没有保存数据的。
            ErrDownload
        }

        recordGetValue(TakaServerLogEvent.v1006_JobEndErr) > 0 -> {
            ErrJob异常
        }

        recordGetValue(AT2.RecordLogError) > 0 -> {
            Err日志异常
        }


        else -> Ok
    }


    val s = """
$r

        """.trimIndent().trim()
    return s
}



