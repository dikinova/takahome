package com.dkn.jvm.ytbtool.download

import com.dkn.dkmp.ytb.Channel100_Dasheng
import com.dkn.dkmp.ytb.ChannelIdHead
import com.dkn.dkmp.ytb.YtbCtt
import com.dkn.jvm.dcommon.AT3

interface ChannelVideoReqIfc : DownloadBaseReqIfc {

    val channelId: String

    val url: String
        get() {

            val isId = channelId.startsWith(ChannelIdHead) && channelId.length == Channel100_Dasheng.chanId.length
            val pre = YtbCtt.ytb_url_https_www_youtube_com

            return when {
                isId -> "${pre}/channel/${channelId}"
                channelId.startsWith("@") -> "$pre/$channelId"
                else -> AT3.never("err66489 bad channelId $channelId")
            }


//            return if (isId)  else
        }

    /*
    只下载最近N个视频
    --max-downloads 10
    只获取最近 N 个视频

     */
    val maxItems get() = 5

    val dateAfterNowDays: Int get() = 10

    val matchFilterOpt: String
        get() {
            return """ --match-filter "live_status=none | live_status=was_live"   """
        }

    val channelCmd_: String
        get() {
            return """
                    --flat-playlist \
                    $matchFilterOpt \
                    --dateafter now-${dateAfterNowDays}days \
                    --playlist-items 1:$maxItems \
                    --max-downloads $maxItems
            
        """.trimIndent().trim()


        }


}


/*




 */



