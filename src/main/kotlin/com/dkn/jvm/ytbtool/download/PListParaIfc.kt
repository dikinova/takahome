package com.dkn.jvm.ytbtool.download

import com.dkn.dkmp.ytb.YtbCtt
import com.takahome.server.p33download.zetc.channel_tool.rate_limit_default_300KB

val PL_PL = "PL"
val PL_自动生成 = "RD"
val PL_Unknow01 = "OLA"

interface PListParaIfc : DownloadBaseReqIfc {

    val plist_id: String

    val url: String
        get() {
//            val isId = channelid.startsWith(ChannelHead)
            assert(listOf(PL_PL, PL_自动生成, PL_Unknow01).any { plist_id.startsWith(it) }) {
                "err46023 $plist_id"
            }
            val pre = YtbCtt.ytb_url_prefix_www_youtube_com2
            return if (true) "${pre}/playlist?list=${plist_id}" else ""
        }

    /*
    只下载最近N个视频
    --max-downloads 10
    只获取最近 N 个视频

            cmd_ytb += f"--write-playlist-metafiles --yes-playlist --playlist-items 1:{items_limit} "



     */
    val max_downloads get() = 3

    val match_filter_opt: String
        get() {
            return """ --match-filter "live_status=none | live_status=was_live"   """
        }

    val plist_cmd_: String
        get() {
            return """
                    --flat-playlist \
                    $match_filter_opt \
                    --playlist-items 1:$max_downloads \
                    --max-downloads ${max_downloads}
                    

            
        """.trimIndent().trim()


        }


    companion object {
        fun simpleA(
            plistId: String, maxDownloads: Int = 100, rateLimit: Long = rate_limit_default_300KB,
        ): PListParaIfc {
            return object : PListParaIfc {
                override val max_downloads: Int = maxDownloads
                override val plist_id: String = plistId
                override var _rate_limit: Long
                    get() = rateLimit
                    set(value) {}
            }
        }
    }


}