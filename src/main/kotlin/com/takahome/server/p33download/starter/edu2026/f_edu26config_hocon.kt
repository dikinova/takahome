package com.takahome.server.p33download.starter.edu2026

import com.dkn.common.acommon.log_info
import com.dkn.dkmp.ytb.YtbUrlItem
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.p33download.DownUrlsRes
import com.takahome.server.p33download.DownloadPhraseConfig
import com.takahome.server.p33download.DownloadPhraseType
import com.takahome.server.p33download.f_DownVideo_200
import com.takahome.server.p33download.user_data.parser.parse_VListMd_ctt_toYtbUrlItem
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType
import com.typesafe.config.ConfigFactory
import kotlinx.serialization.Serializable
import kotlinx.serialization.hocon.Hocon
import java.io.File


fun f_用户配置中是否开启_vphrase_edu2026(): Boolean {
    //todo 该入配置文件之中 将文件路径该入配置参数。
    return true
}

val file_edu2026_hocon = File("/mnt/q/zqd_data/anote_edu2026.vlist.hocon")


fun parse_edu2026_hocon(): Edu2026Data {
    // 1. 使用 Typesafe Config 解析 HOCON
    val config = ConfigFactory.parseString(file_edu2026_hocon.readText())
    val qobj: Edu2026Data = Hocon.decodeFromConfig(Edu2026Data.serializer(), config)
    return qobj
}

fun f_edu2026_data(): List<YtbUrlItem> {
    /*
    返回的顺序 应该按照 video480 720 1080中的顺序进行。

    对于单个视频的分辨率数值，应该采取其中最大的分辨率（3个字段中可能有重复的）。

     */
    if (!file_edu2026_hocon.exists()) {
        log_info("step46720 file does not exist $file_edu2026_hocon")
        return emptyList()
    }

    val edu2026: Edu2026Data = parse_edu2026_hocon()// dkn_json.decodeFromString<Edu2026Data>(file_edu2026_path.readText())

    val lurs = listOf(
        parse_VListMd_ctt_toYtbUrlItem(edu2026.video_480, VideoResolutionType.RES480),
        parse_VListMd_ctt_toYtbUrlItem(edu2026.video_720, VideoResolutionType.RES720),
        parse_VListMd_ctt_toYtbUrlItem(edu2026.video_1080, VideoResolutionType.RES1080),
    ).flatten()

    //获得最大分辨率
    val map_res = mutableMapOf<String, VideoResolutionType>()
    lurs.forEach { yui ->
        map_res[yui.ytbid!!] = yui.folder_res!!
    }

    //去掉重复 并设置最大分辨率
    val lur2 = lurs.distinctBy { it.ytbid!! }
        .onEach { it.folder_res = map_res[it.ytbid!!]!! }

    return lur2
}


fun f_edu26_PhraseConfig(): DownloadPhraseConfig {
    return DownloadPhraseConfig(
        name = "2026edu",
        type = DownloadPhraseType.vphrase,
        once = false,
        percent = 30,

        ).apply {
        run_vphrase = { ->
            /*
            两个字段 json中读取
            获得url直接下载
             */
            val lurs = f_edu2026_data()
                .map { yui: YtbUrlItem ->
                    val dur = DownUrlsRes(
                        urls = yui.ytbid!!.toYtbIdJava().to_ytb_https_video_url(),
                        res = yui.folder_res!!.res
                    )
                    dur
                }

            f_DownVideo_200(lurs)

        }
    }
}

@Serializable
class Edu2026Data(

    val video_480: String,
    val video_720: String,
    val video_1080: String,
) {
    /*

支持多行文本的读取

{
    "res480":"

    ",

    "res720":"

    ",

    "res1080":"

    ",
}

     */


    companion object {

    }
}