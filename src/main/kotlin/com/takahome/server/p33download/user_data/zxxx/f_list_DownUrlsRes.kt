package com.takahome.server.p33download.user_data.zxxx

import com.dkn.common.acommon.NN
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.server.ssh.L
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.p30service.UserDataServiceIfc
import com.takahome.server.p30service.bookmark.FirefoxBKServiceBIfc
import com.takahome.server.p33download.DownUrlsRes
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.user_data.bookmark.loadDurListFromFirefoxJsonFile
import com.takahome.server.p33download.user_data.parser.vlistLoadDurList
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType
import com.takahome.server.p33download.ytdlp.list.plistMetaFilesLoadDurSeq
import java.io.File

fun f_list_DownUrlsRes(us: UserDataServiceIfc): List<DownUrlsRes> {
    /*
    此函数内 需要对多个来源的数据进行合并计算。
分辨率较高的先下载。在数据重复的情况下 会优先下载高分辨率的视频。

    返回数据，尽量保留原来在文件中的顺序。

     */
    val logger = L.logger_download_user
    val fromVList = vlistLoadDurList(us).flatMap { it.toYtbIdSet() }

    /*
    todo 这个类型又转换为ytbid？fuck

     */

    val bkFile = when {
        appPara.dev_para_ffbk_direct_download -> UserDataServiceIfc.app_read_ffbk_file()
        else -> null
    }

    val (fromBookmark: List<YtbIdJava>, file: File?) =
        when {
            bkFile != null -> {
                val (a, bs) = loadDurListFromFirefoxJsonFile()
                val c = a.flatMap { dur: DownUrlsRes -> dur.toYtbIdSet() }
                Pair(c, bs)
            }

            else -> {
                Pair(emptyList(), null)
            }
        }

    /*
    todo 这个plist是从独立的plist目录加载的。
     */
    val fromPList: List<YtbIdJava> = plistMetaFilesLoadDurSeq().flatMap { it.toYtbIdSet() }.toList()
    val ffbkserv = FirefoxBKServiceBIfc.curr
    val bkaudio = fromBookmark.count { it.tmpTagAudio.NN("err35706") }
    val bkaudio2 = fromBookmark.count { ffbkserv.checkTagAudio(it) }
    logger.info("step59809 vlist:${fromVList.size} bookmark:${fromBookmark.size} bkaudio:$bkaudio $bkaudio2 plist:${fromPList.size}")

    /*
    这是获取yvid对应的最大分辨率的设置
     */
    val resMap: Map<YtbIdJava, VideoResolutionType> = run {
        val v = listOf(fromVList, fromBookmark, fromPList).flatten()
            .groupBy { it.id }
            .mapValues { (k, v) -> v.maxBy { it.folderResolution!! }.folderResolution!! }
            .mapKeys { (k, v) -> k.toYtbIdJava() }
        return@run v
    }


    /*
     从黑名单中去掉
     */
    val usz = us
    val mkkids: Set<String> = appCtx.repo_service_base.all_yvids_sequence().toSet()
    val blacklist: Set<YtbIdJava> = usz.video_blacklist.toSet()

    val saa: Sequence<YtbIdJava> = listOf(fromVList, fromBookmark, fromPList)
        .flatten()
        .asSequence()
        .distinctBy { it.id }
        .filter { it.id !in mkkids && it !in blacklist }
        .onEach { it.folderResolution = resMap[it]!! }


    val r: List<DownUrlsRes> = saa
        .map { yvid ->
            val ffbk_serv: FirefoxBKServiceBIfc = FirefoxBKServiceBIfc.curr
            DownUrlsRes(
                yvid = yvid.id,
                urls = yvid.to_ytb_https_video_url(),
                res = yvid.folderResolution!!.res,
                tagAudio = ffbk_serv.checkTagAudio(yvid),
                tagDownload = ffbk_serv.checkTagDownload(yvid),
            )
        }
        .sortedWith(
            /*
            分辨率排列 高分辨率排在前面

            star排列 star高的排在前面

            然后是 audio排在前面

                为什么尽量提前下载audio类型？
                最开始是为了调试。
                后来发现audio下载比较快 文件比较小 容易完成下载。如此提前下载是可以的。

             */
            compareBy<DownUrlsRes>(cp_audio)
                .thenBy(cp_res_desc)
                .thenBy(cp_star_desc)
        )
        .toList()

    val audio_cnt = r.count { it.tagAudio }

    logger.info("step37450 find new direct url: ${r.size} audio_cnt:$audio_cnt")

    return r
}

val cp_res_desc = { dur: DownUrlsRes -> (-1) * dur.res }
val cp_star_desc = { dur: DownUrlsRes ->
    val ffbk_serv: FirefoxBKServiceBIfc = FirefoxBKServiceBIfc.curr
    check(dur.yvid != null) { "err68373" }
    (-1) * when {
        true ->
            ffbk_serv.getTagStar(dur.yvid) ?: 0

        else -> AT3.never()
    }
}
val cp_audio = { dur: DownUrlsRes ->
    when {
        dur.tagAudio -> 0
        else -> 100
    }
}

