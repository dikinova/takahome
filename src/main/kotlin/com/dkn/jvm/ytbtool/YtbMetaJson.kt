package com.dkn.jvm.ytbtool

import com.dkn.common.acommon.NN
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import kotlinx.serialization.Transient
import java.io.File
import java.io.Serializable

/*

这个类记载了非常重要的附属信息。是 meta.json的存储对象。非常重要。
字段等内容的修改必须非常慎重。

 */
@kotlinx.serialization.Serializable
class YtbMetaJson(
    var version: String = "0.1.1",
    val ypid: String? = null,
    val yvid: String?,
    val name: String?,
    val md5sum: String? = null,
    val mtime: Long = 0,
    val only_audio: Boolean = false,
    val files: List<YtbMetaJsonFileInfo> = emptyList(),
    val has_playlist_idx: Boolean? = null,
    val ytb_info_json: YtbInfoJsonJava? = null,
) : Serializable {


    /*
    这是用来存储来自bookmark的信息。
    */
    var tags: List<String>? = null

    /*
    可以用来存储来自bookmark等的信息。表示评分。

    score的范围是0-599之间。

     */
    var score: Int = 0

    fun calStar() = score


    //------------------------------------------------
    @Transient
    var tmpSFIJ: SimpleFileItemJava? = null


    @Transient
    val tmpSFIJ_N get() = tmpSFIJ.NN("err99638")


    @Transient
    var tmpMp4Path: String? = null


    companion object {

        val _dummy = YtbMetaJson(yvid = "dummy", name = "dummy")

        fun File.fname_match_MetaInfoJsonFile_olda(): Boolean {
            val ok = this.name.startsWith("_meta") && this.name.endsWith(".info.json")
            return ok
        }

        fun File.fname_match_SimpleMetaJsonFile(): Boolean {
            val ok = this.name.startsWith("_simple_") && this.name.endsWith(".meta.json")
            return ok
        }

        fun get_simple_metajson_fname(yvid: String): String {
            /*
            这个文件名称 似乎不应该加入epochms之类的数据？应该完全被yvid所决定？
            如果这样 该目录下只能有一个这样的文件？


             */
            return "_simple_[$yvid].meta.json"
        }


    }

}


@kotlinx.serialization.Serializable
class YtbMetaJsonFileInfo(
    val name: String,
    val mtime: String,
    val length: Long,
    val yvid: String?,
) : Serializable

