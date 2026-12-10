package com.takahome.server.p30service.web

import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.ytb.VideoActionType
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.YtbIdSimple
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.web.compo.IMetaJsonData
import com.takahome.server.p30service.web.compo.compo_video_card
import com.takahome.server.p30service.web.compo.general_bottom_links
import com.takahome.server.p30service.web.html.GenCtxIfc
import com.takahome.server.p33download.appPara
import com.takahome.server.p35parser.meili.httpd_url_mp4_demo
import com.takahome.server.p35parser.solr.SolrRepoIfc
import io.javalin.http.Context
import kotlinx.html.div
import kotlinx.html.unsafe

fun route_video_html(ctx: Context, pubFlag: Boolean = false) {

    val solrRepo = SolrRepoIfc.curr

    if (pubFlag) {
        AT2.recordCnt(TakaServerLogEvent.v2420_PubHtmlBegin)
    }

    val yvid = ctx.pathParam("yvid").toYtbIdJava()
    val actionstr = ctx.queryParam("action") ?: "video"
    val action = VideoActionType.valueOf(actionstr)
//    val ss = app_meili_search_service

//    val vdoc = ss.getVideo(yvid)

    val url = VideoServer.yv_video_url(yvid.id)
    val url2 = httpd_url_mp4_demo(yvid)
    val ytburl = yvid.to_ytb_https_video_url()
    var title = ""//(vdoc?.title ?: "unknown-title").take(4)
    title = yvid.toString()
    title = "${if (pubFlag) "Public" else ""} ID " + yvid.id

    val pub_hinta = when {
        pubFlag -> {
            "(如果是从互联网访问，可能需要数秒时间对该视频进行编码，请耐心等待2秒或者2分钟，然后刷新页面即可播放)"
        }
        else -> ""
    }

    val mjData = object : IMetaJsonData {
        override fun metaJsonOfYvid(yvid2: YtbIdSimple): YtbMetaJson? {
            ATAssert(yvid.id == yvid2.id) { "err61978" }
            val docs = solrRepo.queryByIdsFull(listOf(yvid2.id)).toList()
            return docs.getOrNull(0)?.let { sdoc ->
                ktx_json_oneline.decodeFromString(YtbMetaJson.serializer(), sdoc.metaJson!!)
            }
        }
    }

    val gctx = object : GenCtxIfc {
        override val public_flag: Boolean = pubFlag
        override val load_video: Boolean = true
        override val action: VideoActionType = action
        override val metaJsonData: IMetaJsonData = mjData
    }

    val videoDiv = compo_video_card(
        yvid, gctx

    )

    ctx.htmlDsl {

        mainLayout(
            pageTitle = title,
            pubflag = pubFlag,
            encodedInDiv = if (pubFlag) appPara.dev_para_http_transfer_encoded else false,
//            _add_DecodedDiv_EventListener_setupVideo = true,
        ) {
            if (false) {
                //title可能产生敏感词。暂时没有使用。
//                div(classes = "video-head") { +title }

            }

            unsafe {
                +videoDiv
            }

            div(classes = "bottom") {
                div(classes = "video-hint") {
                    unsafe {
                        +general_bottom_links(gctx)
                    }
                    +pub_hinta
                }
            }
        }
    }
}

fun Long.toHumanSize(): String {
    /*
    kotlin函数，用于文件大小的显示。希望能自动切换为K M之类的单位。不要完全显示字节数量。
    */

    val units = arrayOf("B", "K", "M", "G", "T", "P")

    var value = this.toDouble()
    var index = 0

    while (value >= 1024 && index < units.lastIndex) {
        value /= 1024
        index++
    }

    return when {
        index == 0 -> "${value.toInt()} ${units[index]}"
        value >= 100 -> String.format("%.0f %s", value, units[index])
        value >= 10 -> String.format("%.1f %s", value, units[index])
        else -> String.format("%.2f %s", value, units[index])
    }
}


