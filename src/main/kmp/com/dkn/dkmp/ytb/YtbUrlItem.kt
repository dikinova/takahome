package com.dkn.dkmp.ytb

import com.dkn.dkmp.etc.FFBookMarkItem
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class YtbUrlItem(
    val url: String? = null,
    val urlstr: String = "",
    val ytbid: String? = null,
    val ytbip: String? = null,
) {
//    val urlstr get() = url.toString()



    @Transient
    var ffbk:FFBookMarkItem?=null
    var folder_res: VideoResolutionType? = null


    var url_res: VideoResolutionType? = null


    val has_ytbip get() = ytbip != null
    val has_ytbid_only get() = ytbid != null && !has_ytbip

    companion object {
        val _dummy = YtbUrlItem(url = ("http://dummy"), urlstr = "http://dummy")
        val dummy get() = _dummy
    }
}