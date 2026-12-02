@file:OptIn(ExperimentalAtomicApi::class)

package com.dkn.dkmp.ytb

import com.dkn.common.acommon.size_1KB
import com.dkn.common.acommon.splitLinesSimple2025aTextPreprocessor
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi

object YtbCtt : IYtbCtt {

    val FHCT = "ct"
    private val FHCT_ = "$FHCT-"

    //    val ytb_url_prefix_www_youtube_com = "https://www.youtube.com/"
    val ytb_url_prefix_www_youtube_com2 = "https://www.youtube.com"

    val ytb_url_prefix_www_youtube_com_watch = "https://www.youtube.com/watch"

    private val ytb_url_prefix_www_youtube_playlist = "${ytb_url_prefix_www_youtube_com2}/playlist"
    val https_www_youtube_com_shorts = "https://${www_youtube_com_shorts}"

    private val tmpobj = AtomicInt(0)


    val YVID_MOYUN_HotelCalifornia = "gf6v59c5yuY"
    val ytb_url_demo_moyun = "https://www.youtube.com/watch?v=gf6v59c5yuY"
    val ytb_url_demo_see_you_again2024 = "https://www.youtube.com/watch?v=8ezhD4uLRQY"
    val ytb_url_demo_music_guoqin = "https://www.youtube.com/watch?v=IJqR_9GXDR4"

    val ytb_url_demo_ydltest2024_notfound = "https://www.youtube.com/watch?v=BaW_jenozKc"

    //[NA]-【4k】客室乘务员の魅力的な瞬间-｜-Captivating-Moments-of-Flight-Attendants[JZf1ZycS2hg].mp4
    // knDZKVaNt9U
    // GPiB9Z8izQE
//    val ytb_yid_ppp_charminggirl1 = "_k8z5A3FEyo"
//    val ytb_yid_demo_charminggirl2 = "_k8z5A3FEyo"
//    val ytb_yid_demo_charminggirl3 = "_k8z5A3FEyo"

    val ytb_yid_ppps: List<String> by lazy {
        /*
        https://www.youtube.com/watch?v=LZz1GhdMhhk
        https://www.youtube.com/watch?v=oI7x_HotJWU
        https://www.youtube.com/watch?v=P5WyJZsDHoY
        https://www.youtube.com/watch?v=VcP3iYeoLGA
        https://www.youtube.com/watch?v=-Wft4acmHNA

        https://www.youtube.com/watch?v=RDSwjEbU4P8

        https://www.youtube.com/watch?v=2Z0FA3_vp78
        https://www.youtube.com/watch?v=SGmr_9yqxBM

        https://www.youtube.com/watch?v=FmOA0meuUdw


         */
        listOf(
            "LZz1GhdMhhk",
            "oI7x_HotJWU",
            "P5WyJZsDHoY",
            "VcP3iYeoLGA",
            "-Wft4acmHNA",
            "RDSwjEbU4P8",
            "2Z0FA3_vp78",
            "SGmr_9yqxBM",
            "FmOA0meuUdw",

        )

    }

    val yid_test_2026: List<String> by lazy {
        """
        
//适合作为test url
https://www.youtube.com/shorts/oLPuVCxsBNE

//https://www.youtube.com/shorts/DSU_4H7H2Gw

//https://www.youtube.com/shorts/QZxSgIDiqNQ

            
            
        """.trimIndent().trim()
            .splitLinesSimple2025aTextPreprocessor()

    }


    val ytb_channel_autotest_cid_徒步旗手 = "UCETfu038u78m_aOzpZ8EIcQ"
    val ytb_channel_autotest_cid = ytb_channel_autotest_cid_徒步旗手

    val DemoPLAip = "PLQOa26lW-uI81v3bYDjmahPluc8Sx6qjv"
    val DemoPLA = "https://www.youtube.com/playlist?list=${DemoPLAip}"

    val Ytdlp_Cmd = "yt-dlp"


    /*



     */


}

//channelId 都是用这个字符串开头。
val ChannelHead = "UC"


var media_min_filesize_音频视频文件最小长度 = run {
    /*
    现实中 可能存在一些200kb的极短的一句话视频。
    此时的info-json文件反而比较大。这说明需要对info-json进行简化。
    ytdlp似乎没有限制最小视频的功能？
    目前来看 这个参数没有什么意义。
     */
    size_1KB * 200
}


interface IYtbCtt {


    /*
    https://www.youtube.com/watch?v=n7W4eRHZRpY
     */
    val yvid_small_100 get() = "n7W4eRHZRpY"


    companion object {


        val curr: IYtbCtt by lazy {
//            object : IYtbCtt {}
            YtbCtt
        }
    }
}

