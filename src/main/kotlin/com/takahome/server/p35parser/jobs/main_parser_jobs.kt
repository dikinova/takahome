@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p35parser.jobs

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.ktx_json_pretty
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.pgsql.profileValue
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.config.AppConfigJson
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.jobs.inMillis
import com.takahome.server.p33download.jobs.inSeconds
import com.takahome.server.p33download.starter.app_timer_scheduler_fast
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import com.takahome.server.p35parser.meili.MeiliSearchServiceIfc
import com.takahome.server.p35parser.meili.ScanDocDBType
import com.takahome.server.p35parser.meili.etc.MeilisearchIdFetcher
import com.takahome.server.p35parser.meili.f_insert_meili_docsV2
import com.takahome.server.p35parser.solr.SolrRepoIfc
import com.takahome.server.p35parser.solr.insertSolrDocs
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds


private val timerFast get() = app_timer_scheduler_fast
private val timerSlow get() = app_timer_scheduler_slow
fun mainParserJobs() {


    generateIndexHtmlfiles()

    generateEtcdirFiles()

    updateDocDB()

}


fun updateDocDB() {

    val solrRepo = SolrRepoIfc.curr

    if (false) {
        run {
            val period = profileValue(5.minutes, 1.minutes)
            timerSlow.scheduleWithFixedDelay(
                //似乎原来的方法 用fast submit slow是不行的？不会运行？
                catchAllRunnable {
//                    f_insert_meili_docsV2(ScanDocDBType.eUpdate)
                },
                period.inSeconds / 5, period.inSeconds, TimeUnit.SECONDS
            )
        }

        run {
            val period = profileValue(300.minutes, 11.minutes)
            timerSlow.scheduleWithFixedDelay(
                catchAllRunnable {
//                    f_insert_meili_docsV2(ScanDocDBType.eFull)
                },
                period.inSeconds / 5, period.inSeconds, TimeUnit.SECONDS
            )
        }
    }


    run L_RefreshSolrDB@{

        val executor = timerSlow

        run {
            val period = profileValue(10.minutes, 1.minutes)
                .inMillis.let {
                    (AppConfigJson.getEnvJobspanRatio() * it).toLong().milliseconds
                }
            executor.scheduleWithFixedDelay(
                catchAllRunnable {
                    AT2.recordCnt(TakaServerLogEvent.v2334_SolrUpdate + "_Begin", t = true)
                    insertSolrDocs(ScanDocDBType.eUpdate)
                    AT2.recordCnt(TakaServerLogEvent.v2334_SolrUpdate + "_End", t = true)
                },
                period.inSeconds / 5, period.inSeconds, TimeUnit.SECONDS
            )
        }

        run {
            /*
            数量超过 1000*10 间隔300-mnt else 60-mnt
             */
            val vcnt = solrRepo.fetchVideoCount()
            val period = profileValue(
                prod = when {
                    vcnt >= 1000 * 10 -> 6.hours
                    else -> 2.hours
                },
                dev = 11.minutes
            )
            executor.scheduleWithFixedDelay(
                catchAllRunnable {
                    AT2.recordCnt(TakaServerLogEvent.v2334_SolrFull + "_Begin", t = true)
                    insertSolrDocs(ScanDocDBType.eFull)
                    AT2.recordCnt(TakaServerLogEvent.v2334_SolrFull + "_End", t = true)

                },
                5.minutes.inSeconds, period.inSeconds, TimeUnit.SECONDS
            )
        }

        /*
        java中 ScheduledExecutorService.scheduleWithFixedDelay 究竟是如何调度的 时间是如何算
         */
    }


    run {
        val period = profileValue(5.minutes, 1.minutes)
        timerFast.scheduleWithFixedDelay(
            catchAllRunnable {
                if (false) {
                    val serv = MeiliSearchServiceIfc.curr
                    appCtx.state.meili_video_cnt.store(serv.video_index.stats.numberOfDocuments)
                    appCtx.state.meili_plist_cnt.store(serv.plist_index.stats.numberOfDocuments)
                }

                val solrRepo = SolrRepoIfc.curr
                appCtx.state.solr_videos_cnt.store(solrRepo.fetchVideoCount())
            },
            5.seconds.inSeconds, period.inSeconds, TimeUnit.SECONDS
        )

    }

    if (false) {
        val period = profileValue(555.minutes, 1.minutes)
        timerSlow.scheduleWithFixedDelay(
            catchAllRunnable {
                f_export_recent_VideoDocs()
            },
            5.seconds.inSeconds, period.inSeconds, TimeUnit.SECONDS
        )

    }


}


fun f_export_recent_VideoDocs() {
    /*
    这个函数是用来生成一些测试用的数据。
     */
    val dir = File(appDirLayout.app_index_data_dir, "demo_vdocs")
        .makedirsIfNotExist()

    val serv = MeiliSearchServiceIfc.curr

    val FVER = "v1"

    serv.searchVideos(q = "", limit = 1000)
        .forEach { vdoc ->
            val jstr = ktx_json_pretty.encodeToString(vdoc)
            File(dir, "${FVER}_[${vdoc.id}].vdoc.json").writeText(jstr)
        }


    Lrecord_time@ run {
        /*
        统计和尝试一次全部遍历 记录以下需要多少时间
         */

        val start = AtSys_now_ms

        val ids = MeilisearchIdFetcher.getAllDocKeys(serv.video_index)
            .asSequence()
            .map { it.id }
            .toList()

        var acc = 0L
        serv.listVideos(ids.asSequence().map { it.toYtbIdJava() })
            .forEach { vdoc ->
                ATAssert(vdoc.ytb_info_json.duration > 0) { "err41664" }
                acc += vdoc.ytb_info_json.duration
            }

        appLogger.info(
            "step47899 scan meili vdocs. " +
                    "ids:${ids.size.WTS_} " +
                    "dur:${(AtSys_now_ms - start).milliseconds}"
        )


    }


}