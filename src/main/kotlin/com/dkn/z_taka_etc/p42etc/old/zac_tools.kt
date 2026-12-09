package com.dkn.z_taka_etc.p42etc.old

import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.dkn.jvm.bcommon.assure_file_exists
import com.dkn.jvm.ytbtool.parse_CListMD_to_channel_pairs_simple_b
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.load_resfile_as_str
import com.takahome.server.p33download.pojo.ChanId
import com.takahome.server.p33download.user_data.zxxx.UserDataServiceImplA
import com.takahome.server.p33download.user_data.zdkn.f_calsize_通过分辨率和时间长度进行估算
import java.io.File
import kotlin.time.Duration.Companion.minutes

typealias ChanMap = Map<ChanId, YtbChannelInfo>


interface IWalkPara {
    /*
    如果返回true则终止遍历
     */
    fun is_stop(): Boolean

}


fun list_all_chans(ytbchan: File): ChanMap? {
    /*
    /takahome/user/zac
        /Channel
            xxxx.chans.md文件

            kotlin中 遍历某个目录树的所有元素 产生一个sequence 遍历的顺序为前序（父目录在子元素的前面）
            walkTopDown就是这样的遍历器（前序遍历，父元素总在前面，而且是深度优先的搜索）。
     */




    ytbchan.walkTopDown()
        .filter { it.isFile && it.name.endsWith("chans.md") }
    return null

}

val cids_政治_chansmd01: Map<String, YtbChannelInfo> by lazy {

    val res = Res480
    val dur = 120.minutes
    val fpath = "zac/ytb_channel/政治/channels_政治.chans.md"

    val r = load_resfile_as_str(fpath)
        .parse_CListMD_to_channel_pairs_simple_b()
        .associateBy { it.id }
        .also {
            it.values.forEach {
                it.resolution = res
                it.maxFilesize = f_calsize_通过分辨率和时间长度进行估算(
                    res = res,
                    secs = dur.inWholeSeconds.toInt()
                ) //size_1MB * 200
            }
        }


    r

}

fun load_external_resfile(s: String): String {
    val user_dir = (appCtx.userdata_service as UserDataServiceImplA).curr_user_dir().parentFile
    return File(user_dir, s).assure_file_exists()
        .readText()
}


/*

resources/zac/Channel/政治/channels_政治.chans.md



外部目录，就是所有的这个外部资源都在一个特定的目录下

    /takahome/user/zac

    自动搜索频道
        频道的配置也应该是外部目录下的文件
        应该有少量的自动频道搜索下载功能
        单次运行周期内不变。


    外部书签目录的支持
        单次运行周期内不变。
        外部书签文件的支持
        外部目录的子目录。

        书签目录是周期变化的。以1分钟为周期的变化。


    外部黑名单。就是名单上的YI地址不再处理和下载。直接忽略
        外部黑名单可能是较高频率变化的。大概是。以1分钟为周期的变化

    外部直接URL文件也是会周期变化的，以1分钟为单位的变化



 */
private val cids_202509_AI美图_1080_BB_beauty001: Map<String, YtbChannelInfo> by lazy {

    load_resfile_as_str("zac/ytb_channel/girl/channels_beauty001.adoc")
        .parse_CListMD_to_channel_pairs_simple_b()
        .associateBy { it.id }
        .also {
            it.values.forEach {
                it.resolution = Res1080
                it.maxFilesize = f_calsize_通过分辨率和时间长度进行估算(res = Res1080, secs = 60 * 6) //size_1MB * 200
            }
        }

}

fun main() {

    val ss = cids_202509_AI美图_1080_BB_beauty001
    println("size: ${ss.size}")
}

