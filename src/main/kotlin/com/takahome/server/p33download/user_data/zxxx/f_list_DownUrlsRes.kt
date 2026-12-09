package com.takahome.server.p33download.user_data.zxxx

import com.dkn.common.acommon.NN
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.server.ssh.L
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.parse_map_from_dirlike_name
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.p30service.UserDataServiceIfc
import com.takahome.server.p30service.bookmark.FFBKServiceBIfc
import com.takahome.server.p33download.DownUrlsRes
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.user_data.bookmark.f_load_DUR_from_Firefox书签文件
import com.takahome.server.p33download.user_data.zdkn.VideoResolution
import java.io.File

fun vlist_load_DUR(us: UserDataServiceIfc): List<DownUrlsRes> {
    /*
     按照文件名称的自然顺序排序
     */
    val zac_dir = (us).curr_user_dir()

    var fs = File(zac_dir, "Video")
        .listFiles()?.toList() ?: emptyList()

    return fs.sortedBy { it.name }
        .filter { it.name.endsWith("vlist.md") }
        .map { file ->
            DownUrlsRes(
                urls = file.readText(Charsets.UTF_8),
                res = parse_map_from_dirlike_name(
                    file.name.asFilenameDropLastNExts(2)
                )["r"]!!.toInt()
            )
        }

}

fun f_list_DownUrlsRes(us: UserDataServiceIfc): List<DownUrlsRes> {
    /*
    此函数内 需要对多个来源的数据进行合并计算。
分辨率较高的先下载。在数据重复的情况下 会优先下载高分辨率的视频。

    返回数据，尽量保留原来在文件中的顺序。

     */
    val logger = L.logger_download_user
    val fromVList = vlist_load_DUR(us).flatMap { it.toYtbIdSet() }

    /*
    todo 这个类型又转换为ytbid？fuck

     */

    val bkFile = when {
        appPara.dev_para_ffbk_direct_download -> UserDataServiceIfc.app_read_ffbk_file()
        else -> null
    }

    val (fromBookmark: List<YtbIdJava>, ffbkserv: FFBKServiceBIfc?) =
        when {
            bkFile != null -> {
                val (a, bs) = f_load_DUR_from_Firefox书签文件()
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
    val fromPList: List<YtbIdJava> = plist_load_DUR().flatMap { it.toYtbIdSet() }.toList()

    val bkaudio = fromBookmark.count { it.tmpTagAudio.NN("err35706") }
    val bkaudio2 = fromBookmark.count { ffbkserv?.checkTagAudio(it) ?: false }
    logger.info("step59809 vlist:${fromVList.size} bookmark:${fromBookmark.size} bkaudio:$bkaudio $bkaudio2 plist:${fromPList.size}")

    /*
    这是获取yvid对应的最大分辨率的设置
     */
    val resMap: Map<YtbIdJava, VideoResolution> = run {
        val v = listOf(fromVList, fromBookmark, fromPList).flatten()
            .groupBy { it.id }
            .mapValues { (k, v) -> v.maxBy { it.folder_resolution!! }.folder_resolution!! }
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
        .onEach { it.folder_resolution = resMap[it]!! }


    val r: List<DownUrlsRes> = saa
        .map { yvid ->
            val ffbk_serv: FFBKServiceBIfc = FFBKServiceBIfc.curr
            DownUrlsRes(
                yvid = yvid.id,
                urls = yvid.to_ytb_https_video_url(),
                res = yvid.folder_resolution!!.res,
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
    val ffbk_serv: FFBKServiceBIfc = FFBKServiceBIfc.curr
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

