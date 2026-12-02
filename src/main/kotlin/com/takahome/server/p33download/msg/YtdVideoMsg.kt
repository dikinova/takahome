package com.takahome.server.p33download.msg

import kotlinx.serialization.Serializable

@Serializable
data class YtdVideoMsg(
    val yid: String,
    val ms: Long,
    val ok: Boolean = true,
    val file: String? = null,
    val inst: String? = null,
    val repos: String? = null,
    val res: Int = 0,
) {
    /*
    这个类要注意，需要维护稳定。是通信协议的关键部件。

     */
    companion object {

    }
}