package downloader

import com.dkn.dkmp.ytb.ChannelPojo_100_Dasheng
import com.dkn.dkmp.ytb.IYtbCtt
import com.dkn.dkmp.ytb.PListId_LordOfTheFlies
import com.dkn.dkmp.ytb.YtbCtt
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.zetc.channel_tool.ITestChecker
import com.takahome.server.p33download.zetc.channel_tool.TestUtils
import com.takahome.server.p33download.zetc.channel_tool.proxyOptStr
import com.takahome.server.p33download.zetc.channel_tool.testRunTestCheckers
import kotlin.time.Duration.Companion.seconds

suspend fun ftest202611() {
    /*

    下载频道信息 搜索频道下的视频信息

        给出一个频道channel 查询部分视频信息

    下载plist内容信息

     */

    val proxyOpt = appCtx.proxyOptStr()

    val tcs: List<ITestChecker> = listOf(
        TestUtils.tcba("date"),
        TestUtils.tcba("curl --version"),

        /*
        https_proxy=http://192.168.8.80:7894 curl https://www.youtube.com

         */

        //这是注定发生错误的 网址并不存在
        TestUtils.tcba("$proxyOpt curl https://www.youtube22222.com", fexitCode = { it != 0 }),

        TestUtils.tcba("${appPara.sys_para_export_path_env_default}; yt-dlp --version"),

        TestUtils.download_yvid_json(YtbCtt.YVID_MOYUN_HotelCalifornia),

        TestUtils.download_channel(chanId = ChannelPojo_100_Dasheng.id),

        TestUtils.download_plist(plistId = PListId_LordOfTheFlies),

        TestUtils.download_video_simple_a(yvid = IYtbCtt.curr.yvid_small_100),

        /*


         */


//        download_yvid_json(YtbCtt.YVID_MOYUN_HotelCalifornia),

    )

    try {


        testRunTestCheckers(tcs, period = 3.seconds)


    } finally {


        println("step28375 testpre end")

    }


}