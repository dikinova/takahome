package com.takahome.server.z_taka_etc3.deprecated

import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.MyReloadException
import com.dkn.dkmp.ytb.YvidLen
import com.dkn.jvm.bcommon.do_nothing
import com.dkn.jvm.bcommon.file.f_update_file
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.log_warnold
import com.dkn.jvm.bcommon.toJsonStringPretty_fastjson2
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.YtbMetaJsonFileInfo
import com.dkn.jvm.ytbtool.parse_yid_from_filename_by_最后一个正则匹配区域_old
import com.dkn.z_taka_etc1.p42etc.YtbRepoBag
import com.fasterxml.jackson.databind.ObjectMapper
import com.takahome.server.p33download.service.is_ytb_repo_meta_info_json
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import java.io.File


fun fimport_生成DP目录下list_text文件(cfg: ConfigUnknownCIfc, ytbrepo: YtbRepoBag) {
    /*

    首先将pwork下的数据创建git版本控制

    导入repo中的清单数据 规范化


    plist目录没有 list文件则生成list文件
    list_xxxx_[yyyyyy].list.txt

    然后生成中间文件 plist202411.txt

    然后导入repo中的视频文件等数据

    ff书签中的数据

     */

    fun flist_listfiles(pdir: File): List<Pair<File, String>> {
        return pdir.listFiles { file, name -> name.endsWith(".list.txt") }
            .asSequence()
            .map { file ->
                val ypid = parse_yid_from_filename_by_最后一个正则匹配区域_old(file.name) ?: return@map null
                assert(ypid.length > YvidLen)
                Pair(file, ypid)
            }
            .filterNotNull()
            .toList()
    }

    val cc目录DP = ytbrepo.cc目录DP

    var cnt = 0
    cc目录DP.forEach { pcit ->
        val now = System.currentTimeMillis()
        val listfiles = flist_listfiles(pcit.file)
        val files7z = pcit.file.listFiles { f, name -> name.endsWith(".7z") }
            .toList()

        when {
            listfiles.isEmpty() -> {
                val fname = "list_${now}_[${pcit.yid}].list.txt"
///mnt/ss/_DISC_S_/ytb_scan/plists/00f/ct-20_ytbip-PLmoTBn+vOjWTdrRKiljwDBWt-pkLawVWj/_meta[PLmoTBn_vOjWTdrRKiljwDBWt-pkLawVWj].info.json
                val metajson = File(pcit.file, "_meta[${pcit.yid}].info.json")

                when {
                    metajson.exists() -> {
                        val pmj = JSON.parseObject(metajson.readText(), YtbMetaJson::class.java)
//                val pmj = jackson_mapper.readValue(metajson.readText(), PMetaJson::class.java)
                        if (pmj.files.isEmpty()) {
                            log_warnold("warn552 files is empty $metajson")
                        } else {
                            f_update_file(File(pcit.file, fname)) { ctt ->
                                assert(ctt == null)
                                cnt += 1
                                val r = pmj.files.map { it.name }.sorted().joinToString("\n")
                                r
                            }
                        }


                    }

                    files7z.isNotEmpty() -> {
                        f_update_file(File(pcit.file, fname)) { ctt ->
                            assert(ctt == null)
                            cnt += 1
                            val r = files7z.map { it.name }.joinToString("\n")
                            r
                        }
                    }

                    else -> {
                        log_warnold("step881 cannot generate list.txt ${pcit.file}")
                    }
                }


            }


            else -> {
                //do nothing
            }

        }

    }

    if (cnt > 0) {
        throw MyReloadException("step668")
    }


}


fun fimport_导入DP目录下清单数据pmetajson(cfg: ConfigUnknownCIfc, ytbrepo: YtbRepoBag) {
    /*
    正常的dp目录集合 DP-DPE

    ypid
    title
    channel?
    yvid-list

     */
    log2_debug("step96658 fimport_导入DP目录下清单数据 ")
    val DPG = ytbrepo.cc目录DP - ytbrepo.cc目录DPE
    val pmjs = DPG.asSequence()
        .map { pcit ->

            val title = pcit.file.name
            val channel = ""

            val listfile = pcit.file.listFiles { f, name -> name.endsWith(".list.txt") }!!
                .sortedBy { it.name }
                .last()

            val infofile = pcit.file.listFiles { f -> f.is_ytb_repo_meta_info_json() }.first()
            val infojson = JSON.parseObject(infofile.readText(), YtbInfoJsonJava::class.java)

            val pmj = YtbMetaJson(
                ypid = pcit.yid!!,
                yvid = null,
                name = "$channel / $title",
                has_playlist_idx = false,
                files = listfile.readLines().map { ln ->
                    YtbMetaJsonFileInfo(
                        name = ln,
                        mtime = "",
                        length = -1,
                        yvid = parse_yid_from_filename_by_最后一个正则匹配区域_old(ln)!!
                    )
                },
                ytb_info_json = infojson,
            )
            pmj
        }.toList()


    val tfile = File(cfg.personal_work_dir, "tmp_list.json")
    val json = pmjs.toJsonStringPretty_fastjson2()// JSON.toJSONString(pmjs, JSONWriter.Feature.PrettyFormat)
    tfile.writeText(json)
    do_nothing()

}


val jackson_mapper: ObjectMapper = ObjectMapper() // create once, reuse

