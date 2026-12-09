@file:Suppress("SpellCheckingInspection")

package com.takahome.server.p33download

import com.dkn.dkmp.ytb.YtbUrlItem
import com.dkn.dkmp.ytb.https_youtube_com_watch
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.etc.DKResourceUtils
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.download.VideoParaIfc
import com.dkn.jvm.ytbtool.download.VFileItem
import com.dkn.jvm.ytbtool.download.VideoParaSimpleA
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.app_work_save_dir
import com.takahome.server.p33download.service.app_download_direct_url_time_limit
import com.takahome.server.p33download.starter.IJobPara
import com.takahome.server.p33download.starter.SimpleJobPara
import com.takahome.server.p33download.user_data.app_video_bytes_OneDayDownloadLimit
import com.takahome.server.p33download.user_data.parser.parse_VListMd_ctt_toYtbUrlItem
import com.takahome.server.p33download.user_data.zxxx.f_list_DownUrlsRes
import com.takahome.server.p33download.user_data.zdkn.VideoResolution.Companion.toVideoRes
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.video.downloadVideoBatch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

fun load_resfile_as_str(fn: String): String {
    /*
    "zac/ytb_channel/girl/channels_beauty001.adoc"
     */
    return DKResourceUtils.readAsString(fn)
        .also {
//        assert(it.isNotEmpty()) { "err50227 $fn" }
        }
}

fun load_resfile_as_bytes(fn: String) = DKResourceUtils.readAsBytes(fn)


/*
后来临时增加的全局变量 用来传递限制资源的参数
 */
var appState_phraseN_job_para: IJobPara? = null
fun downloadUrlVideosPhraseDirect(jpara: SimpleJobPara) {

//    ytb_down_PListMeta()

    thread_sleep(5.seconds)

    f_DownVideo_200(

        f_list_DownUrlsRes(appCtx.userdata_service)
    )

}


data class DownUrlsRes(
    val urls: String,
    val res: Int,
    val yvid: String? = null,
    val tagAudio: Boolean = false,
    val tagDownload: Boolean = false,
    val info: String? = null
) {
    fun toYtbIdSet(): Set<YtbIdJava> {
        return urls.lines().mapNotNull {
            parseYtbItemFromStrLine(it)?.ytbid?.toYtbIdJava()
        }
            .onEach {
                it.folder_resolution = res.toVideoRes()!!
                it.tmpTagAudio = tagAudio
                it.tmpTagDownload = tagDownload

            }
            .toSet()

    }

    companion object {


    }
}

fun f_DownVideo_200(
    durs: List<DownUrlsRes>,
) {
    /*
    其中的内容 最大的文件限制为 5GB

     */
    val cmds: List<DownCmdV200> = durs.map { dur: DownUrlsRes ->
        val ctt = dur.urls.trim()
        val info = dur.info
        val yuis: List<YtbUrlItem> = parse_VListMd_ctt_toYtbUrlItem(
            ctt,
            res = dur.res.toVideoRes()!!,
            info
        )

        val vds = yuis.map { yui: YtbUrlItem ->
            DownCmdV200(
                yid = yui.ytbid!!,
                url = "${https_youtube_com_watch}?v=${yui.ytbid}",
                resolution = dur.res,
                dur = dur,
                dtype = DownTypeV200.video
            )
        }
        vds
    }
        .flatten()
        .distinctBy { it.yid }

    f_cmdlabel_down001(
        DownCmdSimple(
            eles = cmds,
//            down_bytes_lmt = -1,// loop_limit_评估的bytes,
        ),
        maxsize = VideoParaIfc.maxsize_lmt_5G,

        )
}

fun f_cmdlabel_down001(cmdLabel: ICmdLabel, maxsize: String, _mkk2: List<VFileItem>? = null) {

    //----------------------------------------------
    ATAssert(_mkk2 == null) { "err58932" }
    val mkkids: Set<String> = appCtx.repo_service_base.all_yvids_sequence().toSet()

    if (app_is_prod) {
        /*
        这是探针数据 这个数据没有视频存在 但是应该存在对应的目录
        某些video已经无法访问 unavailable 已经无法下载，曾经下载失败过。 这是为了防止重复失败的下载。
         */
        val rs = appPara.dev_para_check_yvid.map { it }.all { it in mkkids }
        if (!rs) {
            appLogger.warn("warn20884 probe failure. ${mkkids.size}")
        }
    }

    ATAssert(cmdLabel is DownCmdSimple && cmdLabel.eles.all { it.dtype == DownTypeV200.video })

    cmdLabel as DownCmdSimple

    val vps: List<VideoParaSimpleA> = cmdLabel.eles.asSequence()
        .filter { it.yid !in mkkids }
        .map { dcmd: DownCmdV200 ->
            val vp = VideoParaSimpleA(
                yvid = dcmd.yid,
                channel_id = "NA",
                dest_dir = app_work_save_dir(),
                ytb_resolution = dcmd.resolution.toString(),
                maxsize = maxsize,// IVideoPara.maxsize_lmt_1G,
//                localCacheDir = File(work_dir(), "cache"),
//                remote_dir = app_ssh_params.remoteDataDir,
                tag_audio = dcmd.dur.tagAudio,
            )
            vp.infos.add("step98894 from direct job")
            vp
        }.toList()

    val timelmt = if (appState_phraseN_job_para != null) {
        appState_phraseN_job_para!!.v下载总时间限制毫秒.milliseconds.toJavaDuration()
    } else {
        app_download_direct_url_time_limit
    }

    val v今日剩余下载配额: Long = if (appState_phraseN_job_para != null) {
        appState_phraseN_job_para!!.v下载总字节限制
    } else {
        app_video_bytes_OneDayDownloadLimit - appCtx.vTodayDownloaded
    }

    if (v今日剩余下载配额 > 0) {
        log2_info("step36393 start urlsjob. v今日剩余下载配额:${v今日剩余下载配额.WTS_}")
        val drs = YtdlpDownloaderIfc.default().downloadVideoBatch(
            paras = vps,
            vOkRecordKey = TakaServerLogEvent.v2161_DownDirectUrlVideoOk.name,
            v下载总字节额度 = v今日剩余下载配额,// Long.MAX_VALUE,
            v下载时间限制 = timelmt,// Duration.ofSeconds(timelmt.toLong()),
//            nhandler = object : IVNameHandler {},
        )
    }


}

/*

用分辨率1080下载连接 作为list下载。
https://www.youtube.com/watch?v=IJ3bqtsKFDQ&list=RDIJ3bqtsKFDQ&start_radio=1

MelodyIsHere
用分辨率1080下载连接 作为单个视频下载。下载一个video
https://www.youtube.com/watch?v=IJ3bqtsKFDQ&list=RDIJ3bqtsKFDQ&start_radio=1

url
resolution
video or list?
 */


interface ICmdLabel

class DownCmdSimple(
    val resolution: Int? = null,
//    val down_bytes_lmt: Long,
    val eles: List<DownCmdV200>,
) : ICmdLabel {

}

data class DownCmdV200(
    val yid: String,
    val url: String,
    val dtype: DownTypeV200,
    val resolution: Int,
    val dur: DownUrlsRes,
) {

}

enum class DownTypeV200 {
    video, list,
}

class PListLine(val ypid: String)


val PLdemoSimpleA = "PLS3XGZxi7cBV_S3KT9GDJxpGrJIKuijNY"


/*
此处如果限制为3G 则往往在最后的拷贝目录的过程中发生错误。
todo 不知是如何造成的。
/mnt/s/_DISC_S_/2025etc/prod_v100/_ct-2025-10-07_r-145125_ok-yes_tt-freeCodeCamp.org_ytbid-nLRL+NcnK-4/[NA]-Harvard CS50’s Introduction to Programming with Python – Ful.[nLRL_NcnK-4].mp4
这个文件下载了3次 仍然在最后拷贝目录的时候出错。mp4文件无法完成复制。md5校验无法通过。

 */


