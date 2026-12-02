package com.dkn.dkmp.ytb.pojo

import com.dkn.common.acommon.ktx_json_oneline
//import com.dkn.jvm.bcommon.ATassert
import kotlinx.serialization.Serializable

@Serializable
class PListVideoMeta(
    val idx: Int,
    val yvid: String,
    override val title: String,
    val url: String,
    val channel_id: String,
    val channel_title: String,
    val res: Int,
) : IHasIdAndTitle {

    override val id get() = yvid

    /*
    保留原始的下载指令的输出行内容 可以用 YtbVideoInfo 获取其中的内容。
     */
    var output_line: String = ""

    fun outputToYtbVideoInfo(): YtbVideoInfoJson {
        assert(output_line.isNotEmpty()) { "err63118" }

        return ktx_json_oneline.decodeFromString(YtbVideoInfoJson.serializer(), output_line)

    }

    companion object {

    }

}