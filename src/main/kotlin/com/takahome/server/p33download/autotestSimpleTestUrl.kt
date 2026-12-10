package com.takahome.server.p33download

import com.dkn.common.acommon.log_debug
import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.log_warn
import com.dkn.dkmp.ytb.Channel100_Dasheng
//import com.dkn.dkmp.ytb.ChannelId_100_Dasheng
import com.dkn.jvm.bcommon.appIsProd
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.ytbtool.download.DownResult
import com.dkn.jvm.ytbtool.download.ChannelVideoReqIfc
import com.dkn.jvm.ytbtool.download.PListParaIfc
import com.dkn.jvm.ytbtool.download.PQueryListItem
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.channel.channelListVideos
import com.takahome.server.p33download.ytdlp.list.plistListVideos
import com.takahome.server.p33download.ytdlp.video.Demo_PList
import com.takahome.server.p33download.ytdlp.video.videoDownloadSingleJson
import com.takahome.server.p33download.ytdlp.video.videoDownloadSingleSimpleA
import com.takahome.server.p33download.ytdlp.video.ytb_yid_autotest_yid_random
import kotlin.time.Duration.Companion.seconds

fun autotestSimpleTestUrl() {
    val yidSet = ytb_yid_autotest_yid_random(n = if (appIsProd) 2 else 1)
    yidSet.forEach { yvid ->

        L下载视频json@ run {
            AT2.recordCnt(TakaServerLogEvent.v2220_AutoTestStart).log_info()
            appLogger.info("step27676 testurl download start. yid:${yvid}")
            val dres: DownResult? = YtdlpDownloaderIfc.default().videoDownloadSingleJson(yvid)
            val dresok = dres?.ok ?: false
            if (dresok) {
                AT2.recordCnt(TakaServerLogEvent.v2222_AutoTestOk)
            } else {
                AT2.recordCnt(TakaServerLogEvent.v2224_AutoTestError)
            }
            val msg = "step87659 testurl json download end. ok:${dresok}, url:${dres?.url}"
            (if (dresok) appLogger.atInfo() else appLogger.atWarn()).log(msg)
        }

        val checkData = true

        L下载视频数据@ if (checkData) {
            AT2.recordCnt(TakaServerLogEvent.v2220_AutoTestStart).log_info()
            val autoCleanDownloadedAfter = false
            val yid = yvid
            val ytb_resolution = "480"

            val dresok = YtdlpDownloaderIfc.default().videoDownloadSingleSimpleA(
                yvid = yid,
                ytb_resolution = ytb_resolution,
                dest_dir = AppDirLayout.curr.work_test_dir,
//                autoCleanDownloadedAfter = autoCleanDownloadedAfter
            ).ok

            if (dresok) {
                AT2.recordCnt(TakaServerLogEvent.v2222_AutoTestOk)
            } else {
                AT2.recordCnt(TakaServerLogEvent.v2224_AutoTestError)
            }
            val msg = "step78329 testurl video download end. ok:${dresok}, url:${yid}"
            (if (dresok) appLogger.atInfo() else appLogger.atWarn()).log(msg)

        } else {
            log_warn("step78329 jump test download data")
        }

        thread_sleep(3.seconds)
    }


    L下载channel@ run {
        log_debug("step28456 start")
        /*
        更换一个更小从channel 速度能快一些。

         */

        val vps = YtdlpDownloaderIfc.default().channelListVideos(
            object : ChannelVideoReqIfc {
                override val channelId: String
                    get() = Channel100_Dasheng.chanId
            })
            .getOrThrow()
            .map { pit: PQueryListItem ->
                pit
            }

        if (vps.size > 1 && vps.all { it.id.isNotEmpty() }) {
            log_info("step28456 check channel end")
        } else {
            AT2.log_warn("step28456 check channel bad")
        }
    }

    L下载Plist@ run {

        val vpqi = YtdlpDownloaderIfc.default().plistListVideos(object : PListParaIfc {
            /*
            s
             */
            override val plist_id: String = Demo_PList
//            override var _rate_limit: Long
//                get() = rate_limit_default_300KB
//                set(value) {}
        }).getOrThrow()
            .map { pit: PQueryListItem ->
            pit
        }

        if (vpqi.size > 1 && vpqi.all { it.check() }) {
            log_info("step68230 check plist end")
        } else {
            AT2.log_warn("step68230 check plist bad")
        }
    }

}