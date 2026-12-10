package downloader

import com.dkn.dkmp.ytb.*
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.zetc.channel_tool.TestCheckerIfc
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

    val tcsA: List<TestCheckerIfc> = listOf(
        TestUtils.simpleCmdA("date"),
        TestUtils.simpleCmdA("curl --version"),
        /*
        https_proxy=http://192.168.8.80:7894 curl https://www.youtube.com

         */

        //这是注定发生错误的 网址并不存在
        TestUtils.simpleCmdA("$proxyOpt curl https://www.youtube22222.com", cb = { it != 0 }),

        TestUtils.simpleCmdA("${appPara.sys_para_export_path_env_default}; yt-dlp --version"),

        TestUtils.downloadYvidJson(YtbCtt.YVID_MOYUN_HotelCalifornia),

        TestUtils.downloadChannel(chanId = Channel100_Dasheng.chanId),

        TestUtils.downloadPlist(plistId = PListId_LordOfTheFlies),
    )

    val tcsB: List<TestCheckerIfc> = listOf(

        TestUtils.downloadVideoSimpleA(yvid = IYtbCtt.curr.yvid_small_100),

        TestUtils.downloadChannelVideoJsonData(atId = "@" + Channel110_VintageByJim.key),

        TestUtils.downloadChannelVideoJsonData(atId = "@" + Channel120_ABCNews.key),
    )

    val tcs = tcsA + tcsB

    try {

        testRunTestCheckers(tcs, period = 5.seconds)

    } finally {

        println("step28375 testpre end")
    }


}