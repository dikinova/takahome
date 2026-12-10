package com.dkn.dkmp.ytb.pojo

import kotlinx.serialization.Serializable

interface IHasIdAndTitle {
    val id: String
    val title: String
}

/*
这个类是序列化plist数据 并存储到文件系统上的数据。

 */
@Serializable
class PListMeta(
    val ctime: Long = -1,
    val ctime_str: String = "",
    val ypid: String = "",
    val url: String = "",
//    val res: Int = -1,
    val ok: Boolean = false,
    override var title: String = "",

    val videos: List<PListVideoMeta> = listOf(),

    ) : IHasIdAndTitle {

    override val id get() = ypid


    fun fname_of_plist(): String {
        val pm = this
        val daystr_demo = "2025-09-07"
        val jsonfname = "${PListNamePrefix}ct-${pm.ctime_str.take(daystr_demo.length)}[${pm.ypid}].json"
        return jsonfname

    }

    companion object {
        val PListNamePrefix = "plist_"
    }


}