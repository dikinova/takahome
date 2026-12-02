package com.dkn.z_taka_etc1.p42etc


import com.alibaba.fastjson2.JSON
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.jvm.ytbtool.download.VFileItem
import com.takahome.server.p35parser.BuildRepoCoreParaIfc
import java.io.File


fun run_demo_MKK(
    scan_dirs: List<File>,
    core: YtbRepoBag? = null,
): List<VFileItem> {

    val core_para by lazy {
        object : BuildRepoCoreParaIfc {
            override val v允许对文件名称进行规范化: Boolean = true
            override val readonly_mode: Boolean = true
            override val scan_dirs: List<File> = scan_dirs
        }
    }

    val core: YtbRepoBag = core ?: ytb_read_repo_core_2025(core_para)

    val rr: Set<YtbRepoDItem> = core.cc目录DV + core.cc文件FAmp4

    val r = rr.map { yri ->
        VFileItem(sfile = yri.sfi, ytbid = yri.yid!!).apply {
            tmp_yri = yri
        }
    }.toList()

    if (true) {
        /*

        将所有mp4文件VFI中输入info属性 对info属性进行初始化

         */
//        val FA_map = core.cc文件FA.associateBy { it.file }

        r.asSequence()
            .filter { it.tmp_yri!! in core.cc文件FAmp4 }
            .forEach { vfi ->
                val yvid = vfi.ytbid
                val yri = vfi.tmp_yri!!

                val yij = f_get_yij_(core, yvid, yri)


                vfi.tmp_info = yij
            }

    }


    return r
}

fun f_get_yij_(
    core: YtbRepoBag,
    yvid: String,
    yri: YtbRepoDItem,
): YtbInfoJsonJava? {
    val FA_map = core.FA_map

    val simplemeta = YtbMetaJson.get_simple_metajson_fname(yvid)
    val metajson: File = File(yri.sfi.file.parentFile, simplemeta)

    if (metajson !in FA_map || FA_map[metajson]!!.sfi.file_ctt == null) {
        return null
    }

    val jsonstr = String(FA_map[metajson]!!.sfi.file_ctt!!)
    val pij = JSON.parseObject(jsonstr, YtbMetaJson::class.java)
    val yij = pij.ytb_info_json!!// YtbInfoJson.parse_from_ytb_infojson(jsonstr)!!

    return yij
}