package com.dkn.z_taka_etc1.p42etc

import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.EDatasourceType
import com.dkn.common.acommon.EUserResItem
import com.dkn.common.acommon.MyGuid
import com.dkn.dkmp.ytb.UserResItem
import com.dkn.dkmp.ytb.ext_jpg
import com.dkn.dkmp.ytb.ext_webp
import com.dkn.jvm.bcommon.file.name_match_exts
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.ytbtool.*
import com.dkn.jvm.ytbtool.YtbMetaJson.Companion.fname_match_MetaInfoJsonFile_olda
import com.takahome.server.p33download.repo.IBagHasSomeMp4
import java.io.File
import java.io.Serializable


class YtbRepoBag(
    val all_sfis: List<SimpleFileItemJava>,
    val cc目录DA: Set<YtbRepoDItem> = setOf(),
    override val cc目录DV: Set<YtbRepoDItem> = setOf(),
    val cc目录DVE: Set<YtbRepoDItem> = setOf(),
    val cc目录DP: Set<YtbRepoDItem> = setOf(),
    val cc目录DPE: Set<YtbRepoDItem> = setOf(),
    val cc文件FA: Set<YtbRepoDItem> = setOf(),
    override val cc文件FAmp4: Set<YtbRepoDItem> = setOf(),
    val cc文件FV: Set<YtbRepoDItem> = setOf(),
    val cc文件FP: Set<YtbRepoDItem> = setOf(),
    val cc文件FMP: Map<File, List<YtbRepoDItem>> = emptyMap(),
    val cc集合EA: Set<YtbRepoDItem> = setOf(),
    val id列表PA: Set<String> = setOf(),
    val id视频VF: Set<String> = setOf(),
    val id视频VV: Set<String> = setOf(),
    val id视频VV2: Set<String> = setOf(),
    val id视频VP: Set<String> = setOf(),
    val id视频VA: Set<String> = setOf(),
    val id视频VG: Set<String> = setOf(),
    val info_basic: String = "",
    val plists: List<YtbRepoList> = listOf(),
    val pvideos: List<YtbRepoVideo> = listOf(), override val yvids_ctfolder: Set<YtbIdJava> = setOf(),
) : Serializable, IBagHasSomeMp4 {

    val FA_map = this.cc文件FA.associateBy { it.file }

    val pvideos_map: Map<YtbIdJava, YtbRepoVideo> = pvideos.associateBy { it.yid.toYtbIdJava() }

    val cc目录DA_map: Map<YtbIdJava, YtbRepoDItem> = cc目录DA.associateBy { it.yid!!.toYtbIdJava() }

    var FGoodmp4: Set<YtbRepoDItem> = setOf()

    var v今日完成的全部下载量: Long = -1

    fun video_metajson(yvid: YtbIdJava): YtbMetaJson? {
        //按需要加载 防止同时读取大量文件
        val f = (pvideos_map[yvid] ?: return null)
            .src文件.lastOrNull { it.file.fname_match_MetaInfoJsonFile_olda() }
            ?.file ?: return null

        return JSON.parseObject(f.readBytes(), YtbMetaJson::class.java)
    }

    fun img_file(yvid: YtbIdJava): File? {
        return (pvideos_map[yvid] ?: return null)
            .src文件.filter { it.file.name_match_exts(ext_jpg, ext_webp) }
            .maxByOrNull { it.length }?.file
    }

    fun f_获取同目录同yid的MD5文件元素_列表(yri: YtbRepoDItem): List<YtbRepoDItem> {
        val core = this
        val yid = yri.yid
        val files = core.cc文件FMP[yri.file.parentFile]!!
        return files.filter { eyri ->
            eyri.sfi.ext == "md5"
//                        && eyri.file.name.startsWith("_gen_")
                    && eyri.file.nameWithoutExtension.endsWith("[${yid}]")

        }
            .also { assert(it.size >= 0) { "err20178 ${yri.file}" } }
    }

    override val yvids_mp4
        get() = TODO("Not yet implemented")

    companion object {

        val Md5Base32Str = "md5base32"

        private fun get_ytbid_metajson_map(repo: YtbRepoBag): Map<YtbIdJava, YtbMetaJson> {
            return repo.pvideos_map.asSequence()
                .filter { it.value.metajson != null }
                .map { it.key to it.value.metajson!! }
                .toMap()

        }
    }

}


const val AutoGenPrefix = "_gen_"


fun filemp4_to_userresitem(itemfile: YtbRepoDItem): UserResItem {


    return UserResItem(
        guid = MyGuid(itemfile.yid!!),
        title = itemfile.file.name,
        type = EUserResItem.url,
        datasource = EDatasourceType.ytbrepo,
        path = itemfile.file.absolutePath,
        info_json = itemfile.tmp_infojson!!.to_YtbInfoJson(),
    )

}

