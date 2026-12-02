@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p30service


import com.dkn.common.acommon.ytb.InvitationHint
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.YtbIdJava
import com.takahome.installer.InstallAppIfc.Companion.RunLevel49_InitCommonOK
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc
import com.takahome.server.p30service.web.VideoServer
import com.takahome.server.p33download.AppContext
import com.takahome.server.p33download.TakaAppState
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.zetc.MyLoggingThreadFactory
import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi


//@Serializable
class YvTotalReport(
    val yvids: Int,
    var mp4files: Long = -1,
    val yvids_demo: List<String> = emptyList(),
    val run_level: Int = appCtx.runLevel.load(),
    val user_hint: String = InvitationHint.curr.hint,

) {

    val state: TakaAppState = appCtx.state

    var fsitem_size: Long = -1
    var fsctt_size: Long = -1


    companion object {

    }
}


interface GetMp4fileIfc {
    fun file_mp4(yvid: YtbIdJava): File?
}


interface IQueryYvidMp4file : GetMp4fileIfc {
    /*
    如果有匹配的mp4文件 则返回一个
    否则返回null
     */


}

interface IRunJob {
    fun <T> run_job(cb: () -> T): Future<Result<T>>

}

interface CommonServiceIfc {


    fun report(): YvTotalReport


    companion object {

        /*

        需要使用大量内存的 后台运行的 没有实时性的job 最好都通过 crt_single_Scope 运行。
//        lateinit var crt_single_Scope: CoroutineScope

         */

        lateinit var current: CommonServiceIfc
        val current_inited = AtomicBoolean(false)


    }
}


class CommonServiceImpl : CommonServiceIfc, IRunJob {
    override fun <T> run_job(cb: () -> T): Future<Result<T>> {
        AT3.unsupported("err65560")
        // submit 会提交一个任务并返回 Future 对象
        return app_single_thread_scheduler.submit(Callable {
            // runCatching 会执行 cb()，成功返回 Result.success(value)，抛出异常则返回 Result.failure(exception)
            runCatching {
                cb()
            }
        })
    }

    override fun report(): YvTotalReport {
        /*

        report可以非常有限的hit db
        hello不允许 hit db
                    // report必须高性能 不能直接hit db


         */
        val r = YvTotalReport(yvids = 100, mp4files = -1, yvids_demo = listOf())

        if (appCtx.runLevel.load() < RunLevel49_InitCommonOK) {
            return r
        } else {
            val repo = PgSqlRepoIfc.curr

            val MP4ids: List<String> = emptyList() //app_ctx.repo_service_base.MP4ids_ids(11).toList()
//            val yids = MP4ids.take(5)
            val r = YvTotalReport(
                yvids = MP4ids.size,
                mp4files = MP4ids.size.toLong(),
                yvids_demo = appCtx.repo_service.demo_yvids()
                    .take(5)
                    .map { VideoServer.yv_page_video(it).drop("/takahome/".length) },// yids.map { it }
            ).apply {
                fsitem_size = appCtx.tableFsitemCount// repo.count_table_fsitem().toLong()
                fsctt_size = appCtx.tableFscttCount// repo.count_table_fsitem().toLong()
                mp4files = appCtx.tableFsitemMp4Count
            }
            return r
        }

        /*
                app.getAndPost("$PRE/api/ytb/video/{yvid}.html", { route_video_html(it) })
        /takahome/api/ytb/video/xxx.html

         */

    }


    companion object {
        private val app_single_thread_scheduler: ScheduledExecutorService by lazy {
            val executor = Executors.newScheduledThreadPool(
                1,
                MyLoggingThreadFactory()
            )
            executor

        }
    }

}



