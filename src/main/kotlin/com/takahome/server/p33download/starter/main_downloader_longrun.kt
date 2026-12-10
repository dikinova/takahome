@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.starter

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.NN
import com.dkn.common.acommon.alsoAssure
import com.dkn.common.acommon.size_1MB
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.server.ssh.L
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.pgsql.profileValue
import com.takahome.server.p33download.*
import com.takahome.server.p33download.etc.f_cal_TodayDownloaded
import com.takahome.server.p33download.jobs.inMillis
import com.takahome.server.p30service.redis.withRedisLock
import com.takahome.server.p33download.service.toLockName
import com.takahome.server.p33download.service.app_main_job_duration_循环等待时间
import com.takahome.server.p33download.starter.edu2026.f_edu26_PhraseConfig
import com.takahome.server.p33download.starter.edu2026.f_用户配置中是否开启_vphrase_edu2026
import com.takahome.server.p33download.user_data.app_video_bytes_OneDayDownloadLimit
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.channel.ytb_search_channel_自动根据频道列表搜索下载_策略V100
import com.takahome.server.p33download.ytdlp.list.ytb_down_PListMeta
import com.takahome.server.p33download.ytdlp.video.appState_download_video_total_bytes
import com.takahome.server.p33download.zetc.channel_tool.f_DemoChannelTool_run
import com.takahome.server.p33download.zetc.checkSiteOverseaConnection
import com.takahome.server.p33download.zetc.getTodayHour_epoch
import com.takahome.server.p33download.zetc.logDownPhrase
import com.takahome.server.p33download.zetc.sleep_download_with_msg
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds

val appState_download_span_start: AtomicLong = AtomicLong(0L)
val appState_download_span_end: AtomicLong = AtomicLong(0L)

fun daySpanPrepare() {
    logDownPhrase("AutoTest") {
        checkSiteOverseaConnection()

        withRedisLock(
            appCtx.redisClient,
            key = toLockName(appCtx.redisHostKey)
        ) {
            autotestSimpleTestUrl()

            f_DemoChannelTool_run()

            YtdlpDownloaderIfc.default().ytb_down_PListMeta()
        }

    }

}

fun job_phrase_Channel(jpara: SimpleJobPara): JobResult {
    appState_download_video_total_bytes = 0
    logDownPhrase(jpara.phConfig.name) {
        AT2.recordCnt(TakaServerLogEvent.v2121_JobVideoChannelSearchBegin).log_info()
        val down_para = fulldownload_build_para_2025PhraseChan(jpara)
        val drs = ytb_search_channel_自动根据频道列表搜索下载_策略V100(down_para)
    }
    return JobResult(
        downSize = appState_download_video_total_bytes
    )
}


fun job_phrase_Direct(jpara: SimpleJobPara): JobResult {
    appState_download_video_total_bytes = 0
    logDownPhrase(jpara.phConfig.name) {
        try {
            appState_phraseN_job_para = jpara
            AT2.recordCnt(TakaServerLogEvent.v2124_DirectURLDownloadBegin).log_info()
            downloadUrlVideosPhraseDirect(jpara)
        } finally {
            appState_phraseN_job_para = null
        }
    }
    return JobResult(
        downSize = appState_download_video_total_bytes
    )
}


fun job_phrase_VPhrase(jpara: SimpleJobPara): JobResult {

    appState_download_video_total_bytes = 0
    logDownPhrase(jpara.phConfig.name) {
        try {
            appState_phraseN_job_para = jpara
            AT2.recordCnt(TakaServerLogEvent.v2172_vphrasestart).log_info()
            jpara.phConfig.run_vphrase()
        } finally {
            appState_phraseN_job_para = null
        }
    }
    return JobResult(
        downSize = appState_download_video_total_bytes
    )
}

private val log_download_a by lazy { L.ytb_download.A }
private val log_download_b by lazy { L.ytb_download.B }

fun main_download_longrun() {

    val nday每日下载总量上限: Long = app_video_bytes_OneDayDownloadLimit

    val days_start_array: LongArray = run {
        val loopStart = appPara.loop_start
        ATAssert(loopStart in 0..23) { "err10500 $loopStart" }
        val today_hour = getTodayHour_epoch(hour = loopStart)
        (-10..1000).map { today_hour + it * 24.hours.inWholeMilliseconds }.toLongArray()
    }

    LoopApp@ while (true) {

        LoopDaySpan@ while (true) {
            /*
            调度逻辑简化

            L1 设定数据
            M1 设定数据剩余资源计算
            N1 完全分配
            后续 都是完全分配资源，在M和N之间随机选择运行。
            直到资源过少（比如剩余1小时，剩余1GB网络）则终止调度。sleep直到时间结束。


             */
            //new day come now
            log_download_a.log("step35824 start new day")

            daySpanPrepare()
            log_download_b.log("step64144 after prepare")
            val todayNow = AtSys_now_ms
            val today_span_end_epoch: Long =
                days_start_array.firstOrNull { it > todayNow + 6.hours.inMillis }.NN("err77700")
            appState_download_span_end.store(today_span_end_epoch)
            val today_span_start_epoch =
                (today_span_end_epoch - 24.hours.inMillis).coerceAtMost(todayNow)
            appState_download_span_start.store(today_span_start_epoch)// = today_span_start_epoch

            val today_span_downloaded = f_cal_TodayDownloaded(
                todayStart = appState_download_span_start.load()
            )

            var today_time_res: Long = today_span_end_epoch - todayNow
            var today_network_res: Long = nday每日下载总量上限 - today_span_downloaded

            val run_history = mutableListOf<String>()
            val sizezero_phrases = mutableListOf<String>()

            val edu = if (f_用户配置中是否开启_vphrase_edu2026()) listOf(f_edu26_PhraseConfig()) else emptyList()
            val userPhrases = buildList {
                addAll(emptyList<DownloadPhraseConfig>())
                addAll(edu)
                appCtx.userPara.downloadPhrases.filterTo(this) { it.enabled }
            }

            val userPhrasesNotOnce = userPhrases.filter { !it.once }

            fun f_init() {
                userPhrases.forEachIndexed { idx, uph ->
                    uph.tmpIndex = idx
                }

            }

            fun run_phrase_job(pc: DownloadPhraseConfig, cb: () -> JobResult) {
                log_download_a.log("step70264 start phrase ${pc.name}")
                try {
                    val jr = cb()
                    assert(jr.downSize >= 0) { "err33448" }
                    today_network_res -= jr.downSize
                    if (jr.downSize == 0L) {
                        sizezero_phrases.add(pc.name)
                    }
                    log_download_a.log("step70264 end phrase ok. downsize:${jr.downSize.WTS_}")

                } catch (e: Exception) {
                    appLogger.error("err70264 $pc", e)

                } finally {
                    today_time_res = today_span_end_epoch - AT3.fepochMS()
                    run_history.add(pc.name)
                    log_download_a.log("step70264 end phrase ${pc.name}. today-time-res:${today_time_res.milliseconds} today-network-res:${today_network_res.WTS_}")

                    thread_sleep(app_main_job_duration_循环等待时间())

                }
            }

            fun today_has_enough_resourse(): Boolean =
                today_time_res > 1.hours.inMillis
                        && today_network_res > profileValue(size_1MB, size_1MB)

            fun all_NotOnce_downZero() = (userPhrasesNotOnce.map { it.name }.toSet() - sizezero_phrases).isEmpty()

            fun phrase_relative_ratio(phrase: DownloadPhraseConfig): Double {
                val afters = userPhrases.filter { it.tmpIndex >= phrase.tmpIndex }
                assert(afters.isNotEmpty())
                ATAssert(afters.all { it.percent >= 0 }) { "err85096" }
                val asum = afters.sumOf { it.percent }
                val r = if (asum == 0) 0.0 else phrase.percent.toDouble() / asum
                return r.alsoAssure("err60963 $r") { it in 0.0..1.0 }
            }

            fun check() {
                assert(userPhrases.all { it.tmpIndex >= 0 }) { "err84157" }
            }

            f_init()
            check()

            var loopIndex = 0
            LLoopOuterA@ while (true) {

                LLoopFor@ for ((_index, phConfig: DownloadPhraseConfig) in userPhrases.withIndex()) {
                    log_download_a.log("step20048 phrase ${phConfig.name} ")

                    val fjob = when {
                        phConfig.type == DownloadPhraseType.chan -> ::job_phrase_Channel
                        phConfig.type == DownloadPhraseType.direct -> ::job_phrase_Direct
                        phConfig.type == DownloadPhraseType.vphrase -> ::job_phrase_VPhrase
                        else -> AT3.never()
                    }

                    when {

                        LNoResource@ !today_has_enough_resourse() -> {
                            log_download_a.log("step20048 today no enough resourse $today_time_res")
                            AT2.recordCnt(TakaServerLogEvent.v2173_NoMoreResource, msg = AT3.dt_str_simple_a)
                            sleep_download_with_msg(
                                dur = if (today_time_res > 0) today_time_res.milliseconds else Duration.ZERO,
                                msg = "no enough resource"
                            )
                            break@LLoopOuterA
                        }

                        LNoMoreWork@ loopIndex > 0 && all_NotOnce_downZero() -> {
                            log_download_a.log("step20048 today no more work")
                            AT2.recordCnt(TakaServerLogEvent.v2173_NoMoreWork, msg = AT3.dt_str_simple_a)
                            sleep_download_with_msg(
                                if (today_time_res > 0) today_time_res.milliseconds else Duration.ZERO,
                                msg = "no more work"
                            )
                            break@LLoopOuterA
                        }

                        LOnce@ loopIndex > 0 && phConfig.once -> continue@LLoopFor

                        else -> {
                            val r = if (loopIndex == 0) {
                                phrase_relative_ratio(phConfig)
                            } else {
                                1.0
                            }
                            run_phrase_job(phConfig) {
                                fjob(
                                    SimpleJobPara(
                                        timeLmt = (r * today_time_res).toLong(),
                                        sizeLmt = (r * today_network_res).toLong(),
                                        phConfig = phConfig,
                                    )
                                )
                            }
                        }
                    }
                }

                loopIndex += 1
            }
        }
    }

    /*
    这种纯粹面向过程的使用嵌套while循环的方式 很久没有写这种代码了。

    似乎也是攻坚的一种有效手段。
    在算法构思的指导下 也是一种有效的创造代码和算法的一种有效办法。

    能否转换为函数进行抽象呢？也许可以思考一下。
     */
}




