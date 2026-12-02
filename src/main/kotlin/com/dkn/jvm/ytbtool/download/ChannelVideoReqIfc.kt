package com.dkn.jvm.ytbtool.download

import com.dkn.dkmp.ytb.ChannelHead
import com.dkn.dkmp.ytb.ChannelId_100_Dasheng
import com.dkn.dkmp.ytb.YtbCtt
import com.dkn.jvm.dcommon.AT3

interface ChannelVideoReqIfc : DownloadBaseReqIfc {

    val channel_id: String

    val url: String
        get() {

            val isId = channel_id.startsWith(ChannelHead) && channel_id.length == ChannelId_100_Dasheng.length
            val pre = YtbCtt.ytb_url_prefix_www_youtube_com2

            return when {
                isId -> "${pre}/channel/${channel_id}"
                channel_id.startsWith("@") -> "$pre/$channel_id"
                else -> AT3.never()//"$pre/@$channel_id"
            }


//            return if (isId)  else
        }

    /*
    只下载最近N个视频
    --max-downloads 10
    只获取最近 N 个视频

     */
    val max_downloads get() = 5

    val dateafter_days:Int get() = 5

    val match_filter_opt: String
        get() {
            return """ --match-filter "live_status=none | live_status=was_live"   """
        }

    val channel_cmd_: String
        get() {
            return """
                    --flat-playlist \
                    $match_filter_opt \
                    --dateafter now-${dateafter_days}days \
                    --playlist-items 1:$max_downloads \
                    --max-downloads ${max_downloads}
            
        """.trimIndent().trim()


        }


}


/*




 */



