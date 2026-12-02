package com.dkn.dkmp.ytb.pojo

import com.dkn.common.acommon.size_1MB
import com.dkn.common.acommon.trimToNull
import com.dkn.dkmp.ytb.IYtbChannelInfo
import com.dkn.dkmp.ytb.UC_Boiling_Rocket
import com.dkn.common.acommon.channel_title_lmt
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/*
这个数据是 用户自己手动创建的一些频道数据。

 */
@Serializable
class YtbChannelInfo(
    override val id: String,
    override var title: String,
    var atid: String? = null,
    //video-res：int 视频分辨率
    override var resolution: Int? = null,
    //max-filesize：int 文件大小上限
    var maxFilesize: Long = size_1MB * 1000,
    //------------------------
//    val category: String? = Cat_etc,
//    val maxn: Int = 3,
//
//    val pids: List<String> = listOf(),
) : IYtbChannelInfo {

    var from_file_name: String? = null

    @Transient
    val id_uc get() = id

//    fun to_simplestr(): String {
//        return "id:$id_uc title:$title"
//    }

    fun check_a() {
        check(id.startsWith("UC") && id.length == UC_Boiling_Rocket.length)
        check(title.trimToNull() != null && title.trimToNull()!!.length <= channel_title_lmt)
    }

    override fun toSimpleStr(): String {
        return "id:$id title:$title"
    }

}