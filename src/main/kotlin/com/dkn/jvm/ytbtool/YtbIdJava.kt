package com.dkn.jvm.ytbtool

import com.dkn.common.acommon.AtSys
import com.dkn.common.acommon.ytb.YtbConf
import com.dkn.common.acommon.ytb.is_yid_original
import com.dkn.common.acommon.ytb.to_yid_encoded
import com.dkn.common.acommon.ytb.to_yid_original
import com.dkn.dkmp.ytb.YvidLen
import com.dkn.dkmp.ytb.www_youtube_com_watch
import com.takahome.server.p33download.user_data.bookmark.YtbIdFFBKMetaIfc
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient


interface YtbIdIfc {
    val id: String

    val is_yvid get() = id.length == YvidLen

    @Transient
    val yvid get() = this.also { require(it.is_yvid) { "err46019 $it" } }.id

    @Transient
    val ypid get() = this.also { require(it.is_yvid) { "err39198 $it" } }.id
    val is_ypid get() = !is_yvid && id.length > YvidLen// id.startsWith("PL")

    fun to_encoded_with_prefix(prefix: String): String {
        check(prefix in YtbConf.IdPrefixList)
        return "$prefix-${id.to_yid_encoded()}"
    }

    fun to_ytbrepo_fname_MetaInfoJson(): String {
        return "_meta[${id}].info.json"
    }

    fun to_encoded(): String {
        return this.id.to_yid_encoded()
    }

    fun to_ytb_https_video_url(): String {
        check(id.length == YvidLen)
        return when {
            id.length == YvidLen -> "https://${www_youtube_com_watch}?v=${id}"
            else -> AtSys.never()
        }
    }

}

@Serializable
data class YtbIdSimple(override val id: String) : YtbIdIfc {
    /*
    这个类唯一的key必须是id 并且 不能有任何其他字段。

     */

    init {
        check(id.is_yid_original())
        check(id.length >= YvidLen)
    }

    companion object {
    }

}


@Serializable
data class YtbIdJava(override val id: String) : YtbIdIfc, YtbIdFFBKMetaIfc {
    /*

     */

    init {
        check(id.is_yid_original())
        check(id.length >= YvidLen)
    }

    @Transient
    var folderResolution: VideoResolutionType? = null


    @Transient
    var tmpFFBKGuid: String? = null

    @Transient
    var tmpTagStar: Int? = null

    @Transient
    var tmpTagDownload: Boolean? = null//false

    @Transient
    var tmpTagAudio: Boolean? = null

    @Transient
    var tmpTags: List<String>? = null//emptyList()


    /*
        def to_str_with_prefix(self) -> str:
            assert self.prefix in YtbConf.IdPrefixList
            assert re.fullmatch(ytb_reg_simple_id_all, self.id_original), "err44685"
            assert self.prefix and self.id_original and len(self.myid) >= 11, "err92422"
            return f"{self.prefix}-{self.myid}"
     */


    override val tagStar: Int? get() = tmpTagStar

    override val tagDownloading: Boolean? get() = tmpTagDownload

    companion object {
    }

}


fun String.toYtbIdJava(): YtbIdJava {
    return YtbIdJava(id = this.to_yid_original())
}


fun String.toYtbIdSimple(): YtbIdSimple {
    return YtbIdSimple(id = this.to_yid_original())
}

