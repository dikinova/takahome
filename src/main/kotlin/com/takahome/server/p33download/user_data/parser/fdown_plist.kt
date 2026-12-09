package com.takahome.server.p33download.user_data.parser

import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.dkmp.ytb.https_youtube_com_watch
import com.dkn.dkmp.ytb.pojo.PListMeta
import com.dkn.dkmp.ytb.pojo.PListVideoMeta
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.download.PListParaIfc
import com.dkn.jvm.ytbtool.download.PQueryListItem
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.app_plist_dir
import com.takahome.server.p33download.PListLine
import com.takahome.server.p33download.user_data.zxxx.plist_load_all_PListMeta
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.list.plistListVideos
import com.takahome.server.p33download.zetc.channel_tool.rate_limit_default_500KB
import java.io.File

fun fdown_plist(file: File, res: Int, limit: Int = Int.MAX_VALUE) {

    /*

从 plistMD 文件列表下载 并将结果持久化到特定目录和文件中。

    找到不存在的plist 进行下载。

    每个plist保存为单独的文件

        plist.json

        plist-id
        下载日期 时间
        结果：
            是否成功
            video列表
                id title channel-id ....

        data/plist/

在 DownDirectUrl中
    将对应的url加入进去


//    val fname = "down_plist_480.md"

     */
    val downloaded_plmeta: Map<String, PListMeta> = plist_load_all_PListMeta().associateBy { it.ypid }
    val plists: List<PListLine> = parse_PListMD_file(file, downloaded_plmeta.keys, limit)

    plists.forEach { plist ->
        val vps: List<PQueryListItem> = YtdlpDownloaderIfc.default().plistListVideos(
            object : PListParaIfc {
            override val max_downloads: Int = 100
            override val plist_id: String = plist.ypid
            override var _rate_limit: Long
                get() = rate_limit_default_500KB
                set(value) {}
        }).getOrThrow()

        if (vps.isEmpty()) {
            AT2.recordCnt(TakaServerLogEvent.v2145_DownPListEmpty).log_info(plist.ypid)
        } else {
            val pvms = vps.mapIndexed { idx, v: PQueryListItem ->
                PListVideoMeta(
                    idx = idx,
                    yvid = v.id,
                    title = v.title,
                    url = v.id.toYtbIdJava().to_ytb_https_video_url(),
                    channel_id = v.channel_id,
                    channel_title = v.channel,
                    res = res,
                ).apply {
                    output_line = v.output_line
                }
            }

            val pm = PListMeta(
                ctime = AT3.fepochMS(),
                ctime_str = AT3.dt_datetime_str_logger(),
                ypid = plist.ypid,
                url = "${https_youtube_com_watch}?list=${plist.ypid}",
                ok = true,
                videos = pvms,
            )

            val jsonstr = ktx_json_oneline.encodeToString(PListMeta.serializer(), pm)
            File(app_plist_dir, pm.fname_of_plist())
                .also {
                    assert(it.exists().not()) {
                        "err44062 $it"
                    }
                }
                .writeText(jsonstr)

            AT2.recordCnt(TakaServerLogEvent.v2146_DownPListOk).log_info(plist.ypid)
        }
    }
}