package com.takahome.server.p30service.web.compo

import com.dkn.common.acommon.ytb.ATI
import com.dkn.common.acommon.ytb.VideoActionType
import com.dkn.common.acommon.ytb.appCommon
import com.dkn.jvm.bcommon.etc.DateTimeUtils
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.toYtbIdSimple
import com.takahome.server.p30service.bookmark.FFBKServiceBIfc
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc
import com.takahome.server.p30service.web.VideoServer
import com.takahome.server.p30service.web.html.IGenCtx
import com.takahome.server.p30service.web.html.compressBlankLines
import com.takahome.server.p30service.web.toHumanSize
import com.takahome.server.p30service.web.ytb_html_video_style
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.config.AppConfigJson.Companion.replaceEnv
//import com.takahome.server.jcommon.etc.replaceEnv
import io.ktor.util.*
import kotlinx.html.*
import kotlinx.html.stream.createHTML
import java.io.File
import java.time.LocalDateTime
import kotlin.time.Duration.Companion.seconds


fun compo_video_card(
    yvid: YtbIdJava,
    gctx: IGenCtx,
): String {
    var htmlVideoID: String? = null
//    ATAssert(htmlVideoID == null) { "err38529" }
//    val ss = app_meili_search_service
//    val ws2 = WebService2.curr
    val ffbkserv = FFBKServiceBIfc.curr

    val pgrepo = PgSqlRepoIfc.curr

    val ymj: YtbMetaJson? = when {
        gctx.metaJsonData != null -> {
            gctx.metaJsonData!!.metaJsonOfYvid(yvid.id.toYtbIdSimple())
        }

        else -> {
            val rserv = appCtx.repo_service_old
            val ymja = rserv.save_bag.yvidToMetaJsonMap[yvid]
            val ymjb = rserv.repos_bag.yvidToMetaJsonMap[yvid]
            (ymja ?: ymjb)
        }
    }// ws2.getYMJById(yvid)

    val page_yvideo = VideoServer.yv_page_video(yvid.id)

    val video_lan_single_href = appPara.url_lan_prefix.replaceEnv().trimRightSlash() + VideoServer.yv_page_video(yvid.id)
    val video_wan_single_href = appPara.url_public_prefix.trimRightSlash() + VideoServer.yv_page_video_public(yvid.id)
    val video_single_href = if (gctx.public_flag) video_wan_single_href else video_lan_single_href

    val public_prefix = appPara.url_public_prefix.trimRightSlash()
    val public_link = when {
        public_prefix.isNotEmpty() && !gctx.public_flag -> {
            """
        <a href="${video_wan_single_href}?action=${VideoActionType.video}" target="_blank" rel="noopener noreferrer" >play on Single Page Public </a>
        
        <a href="${video_wan_single_href}?action=${VideoActionType.audio}" target="_blank" rel="noopener noreferrer" >play audio</a>
        
                """.trimIndent()
        }

        public_prefix.isNotEmpty() && gctx.public_flag -> {
            """
        <a href="${video_wan_single_href}?action=${VideoActionType.audio}" target="_blank" rel="noopener noreferrer" >play audio</a>
            
            
                """.trimIndent()
        }

        else -> ""

    }

    val urlvideo = VideoServer.yv_video_url(yvid.id)
////    val url = if (!publicFlag) urlvideo else ""
////        VideoServer.yv_video_url_public(yvid.id)
//    val url2 = httpd_url_mp4_demo(yvid)
    val ytburl = yvid.to_ytb_https_video_url()

    val title = ymj?.ytb_info_json?.title ?: "unknown-title"
    val sfijfile: File? = ymj?.tmpSFIJ?.file

    //todo 此处可以优化 改成批量化的查询 然后将数据放置在gctx变量中 从而获取数据。
    val mp4file = pgrepo.file_mp4(yvid)
    /*
    点击打开新页面 在本地播放？


new tab中打开ytb对应channel的页面？

打开ytb对应plist的页面？

如何在markdown中加入html元素 并且要求markdown必须严格按照html进行呈现

video div增加
    file name
    点赞 view等数据
    下载视频文件
    视频文件大小
    时间长度
    mdate udate
    分辨率
    ffbk-tags


     */

//    var title = (vdoc?.title ?: "unknown-title").take(4)
//    var titlea = yvid.toString()
    val titlea = "${if (gctx.public_flag) "Public" else ""} ID " + yvid.id

    val tagstr = ffbkserv.getTags(yvid).joinToString(", ")


    val poster = when {
        !gctx.public_flag -> VideoServer.yv_image_url(yvid.id)
        gctx.public_flag -> ""
        else -> ATI.curr.never()
    }

    val etcDiv: String? by lazy {
        AT3.unsupported()
        if (ymj?.ytb_info_json == null) null else {
            val yijn = ymj.ytb_info_json
            """
            <div class="video-etc">
            点赞-${yijn.like_count},
            浏览-${yijn.view_count},
            stars-${ymj.calStar() ?: appPara.sys_para_span_star_default},
            上传时间-${yijn.upload_date},
            下载时间-${sfijfile?.lastModified()?.asEpochMillisToLocalDateTime()},
            文件大小-${yijn.filesize_approx.WTS_},
            时间长度-${ymj.ytb_info_json?.duration?.seconds.toString()},
            分辨率-${ymj.ytb_info_json?.resolution},
            频道-${yijn.channel},
            </div>            
            
            <a href="${yijn.channel_url}" target="_blank" rel="noopener noreferrer" >
            ${yijn.channel} Chan on YTB</a>
            
            
        """.trimIndent()
        }


    }


    fun etcDiv2(): TmpR? {
        return if (ymj?.ytb_info_json == null) {
            null
        } else {
            val yijn = ymj.ytb_info_json

            data class Item(val label: String, val value: String)

            val items = listOf(
                Item("点赞", "${yijn.like_count}"),
                Item("浏览", "${yijn.view_count}"),
                Item("stars", "${ymj.calStar()}"),
                Item(
                    "上传日期",
                    yijn.upload_date_LocalDateTime().format_date_simple_10()
                ),
                Item("下载日期", "${mp4file?.lastModified()?.asEpochMillisToLocalDateTime()?.format_date_simple_10()}"),
                Item("文件大小", "${yijn.filesize_approx.toHumanSize()}"),
                Item("时间长度", "${ymj.ytb_info_json?.duration?.seconds.toString()}"),
                Item("分辨率", "${ymj.ytb_info_json?.resolution}"),
                Item("频道", "${yijn.channel}"),
            )

            val etcs = createHTML()
                .div("video-etc") {
                    items.forEach { item ->
                        videoInfoRow(
                            label = item.label,
                            value = item.value,
                        )
                    }
                }

            val chana = createHTML()
                .div("video-chan") {
                    a(href = yijn.channel_url) {
                        target = "_blank"
                        rel = "noopener noreferrer"
                        +"channel ${yijn.channel} on YTB"
                    }
                }

            TmpR(etcs, chana)
        }
    }


    /*

    一个html页面内有多个video标签。希望任意一个video点击播放开始（或者播放resume）的时候，都将其余的所有video（如果在播放中）都设置为pause
    应该如何写代码


     */

    val videoTagId = appCommon.build_tagId(
        yvid.id, gctx.public_flag,
        loadVideo = gctx.load_video,
        action = gctx.action
    )
    val _htmlVideoID = """ id=${videoTagId} """ //vtagId//if (htmlVideoID != null) """ id="$htmlVideoID" """ else ""


    val video_html = run {
        val VER = 1
        when (VER) {


            1 -> {
                /*
                mx-auto是用来居中的 不需要居中就去掉。

com.takahome.installer.main(classes = "w-100 px-2 px-md-3") {
    video(classes = "d-block") {
        style = "max-width: 100%; max-height: 333px;"
    }
}

                 */

                val style = ""// "max-width: 100%; max-height: 333px;"

                """
                    <div class="video-head">${titlea.escapeHTML()}</div>

                    <video 
                       ${_htmlVideoID}
                       class="d-block"
                       controls 
                       poster="$poster" 
                       style="$style"
                       preload="none">
                       
                      <source src="${if (!gctx.public_flag) urlvideo else ""}" type="video/mp4">
                      
                    </video>   
                        
                """.trimIndent()
            }

            0 -> {
                AT3.unsupported()
                """
                    <video 
                       ${_htmlVideoID}
                       class="img-fluid"
                       controls 
                       poster="$poster" 
                       style="$ytb_html_video_style"
                       preload="none">
                       
                      <source src="${if (!gctx.public_flag) urlvideo else ""}" type="video/mp4">
                    </video>   
                        
                """.trimIndent()
            }

            else -> AT3.never()
        }
    }

    val vidio_meta2: String = createHTML().div {

        val etd = etcDiv2()

        unsafe {
            raw(etd?.etc ?: "")
        }

        videoInfoRow(label = "tag", value = "$tagstr")

        unsafe {
            raw(etd?.chan ?: "")
        }

        div(classes = "video-note") {
            div("video-note-label") { +"note" }
            pre("video-note-value") { +(ymj?.ytb_info_json?.description?.compressBlankLines() ?: "") }
        }

//        videoInfoRow(label = "note", value = "${ymj?.ytb_info_json?.description?.compressBlankLines()}")

        if (!gctx.public_flag) {
            div(classes = "video-etc") {
                videoInfoRow(label = "file", value = "$mp4file")

                videoInfoRow(label = "url", value = "$urlvideo")
            }
        }

    }


    val tt = """
        
<div class="video-container card">      
  <div class="card-body">
  
    $video_html    
    
    <h3 class="video-title">$title</h3>
    
    <div class="video-links">
    
        <a href="$ytburl" target="_blank" rel="noopener noreferrer" >play on YTB</a>
    
        <a href="$video_single_href" target="_blank" rel="noopener noreferrer" >play on Single Page</a>
        
        $public_link
    
    </div>
    
    ${vidio_meta2}

    <div style="display:none">
    
        <div class="video-file">file: ${mp4file}</div>
        
        <div class="video-url">${yvid.id} url: ${urlvideo}</div>
        
        <div class="video-tags">tags: ${tagstr}</div>
        
        <div class="video-note">
        </div>    
    
    </div>
    

    
  </div>
  
</div>   
            
        """.trimIndent()




    return tt
}


fun FlowContent.videoInfoRow(
    label: String,
    value: String,
    classes: String = "",
    valueClass: String = ""
) {

    val classes = if (classes.isEmpty()) "video-data-$label" else classes

    div("video-info-row $classes".trim()) {
        div("video-info-label") {
            +label
        }

        div("video-info-value $valueClass".trim()) {
            +value
        }
    }
}


private data class TmpR(val etc: String, val chan: String)


fun String.trimRightSlash() = this.trim().dropLastWhile { it == '/' }


fun Long.asEpochMillisToLocalDateTime() = DateTimeUtils.epochMillisToLocalDateTime(this)

fun LocalDateTime.format_date_simple_10(): String = this.toString().take("2025-09-19".length)

//LocalDateTime 默认的 toString() 就是这种 ISO-8601 格式： //2025-09-19T05:42:00.804

