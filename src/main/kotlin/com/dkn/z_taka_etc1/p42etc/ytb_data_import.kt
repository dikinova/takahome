package com.dkn.z_taka_etc1.p42etc

import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.EDatasourceType
import com.dkn.common.acommon.EUserResItem
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.log2_trace
import com.dkn.jvm.bcommon.toJsonStringPretty_fastjson2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.YtbRepoVideo
import com.dkn.jvm.ytbtool.parse_yid_from_filename_by_最后一个正则匹配区域_old
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.jcommon.MyGuidJava
import com.takahome.server.jcommon.UserResItemJava
import com.takahome.server.p33download.service.is_ytb_repo_meta_info_json
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import java.io.File

fun fimport_导入ytbrepo以及DP目录下清单数据(cfgx: ConfigUnknownCIfc, repo_core: YtbRepoBag): List<UserResItemJava> {
    /*
    正常的dp目录集合 DP-DPE

    ypid
    title
    channel?
    yvid-list

     */
    log2_debug("step34903 ")

    val DVG = repo_core.cc目录DV - repo_core.cc目录DVE
    val yvmap: Map<String?, UserResItemJava> = DVG.asSequence()
        .map { yvdir ->
            val yv: YtbRepoVideo = repo_core.pvideos_map[yvdir.yid!!.toYtbIdJava()]!!
            val tt = yvdir.metajson?.ytb_info_json?.title ?: ""
            val yvid = yvdir.yid!!
            UserResItemJava(
                guid = MyGuidJava(value = AT3.uuid_str()),
                title = tt,
                type = EUserResItem.url,
                datasource = EDatasourceType.ytbrepo,
                url = yvid.toYtbIdJava().to_ytb_https_video_url(),// "https://ytb/$yvid",
                yvid = yvid,
            ).apply {
                val mp4file = repo_core.pvideos_map[yvdir.yid!!.toYtbIdJava()]!!.src文件
                    .filter { it.ext == ext_mp4 }.last()
                zytb_ditem = mp4file
                rvideo = yv
            }

        }
        .associateBy { it.yvid }


    val DPG = repo_core.cc目录DP - repo_core.cc目录DPE
    val pmjs: List<UserResItemJava> = DPG.asSequence()
        .map { pcit ->
            log2_trace("step25365 ${pcit.file}")
            val listfile = pcit.file.listFiles { f, name -> name.endsWith(".list.txt") }!!
                .maxByOrNull { it.name }!!

            val infofile = pcit.file.listFiles { f -> f.is_ytb_repo_meta_info_json() }.first()
            val infojson = JSON.parseObject(infofile.readText(), YtbInfoJsonJava::class.java)

            val title = infojson!!.title

            val pguid = AT3.uuid_str()

            val pmj = UserResItemJava(
                mtime = AT3.fepochMS(),
                guid = MyGuidJava(value = pguid),
                title = "$title",
                type = EUserResItem.dir,
                datasource = EDatasourceType.ytbrepo,
                url = "https://ytb/${pcit.yid!!}",
                yvid = pcit.yid!!,
                ychannel = infojson.channel,
                ychannel_id = infojson.channel_id,
                children = listfile.readLines().mapNotNull { ln ->
                    val yvid = parse_yid_from_filename_by_最后一个正则匹配区域_old(ln)!!
                    yvmap[yvid]
//                    UserResItem(
//                        mtime = AT3.fepochMS(),
//                        guid = MyGuid(value = AT3.uuid_str()),
//                        title = ln,
//                        type = EUserResItem.url,
//                        datasource = EDatasourceType.ytbrepo,
//                        url = "https://ytb/$yvid",
//                        yvid = yvid,
//                    ).apply {
//                        tmpParentGuid = MyGuid(value = pguid)
//
//                    }
                }
                    .toMutableList(),
            )
            /*
              val children: ArrayList<MyResItem> = arrayListOf(),
    val url: String? = null,
    val yvid: String? = null,
    val ui_order: Int = 100,
    val tags: String? = null,
    val typeCode: Int = 0,
             */


//            val pmj = PMetaJson(
//                ypid = pcit.yid!!,
//                yvid = null,
//                name = "$channel / $title",
//                has_playlist_idx = false,
//                files = listfile.readLines().map { ln ->
//                    PMetaFileInfo(
//                        name = ln,
//                        mtime = "",
//                        length = -1,
//                        yvid = parse_yid_from_filename(ln)!!
//                    )
//                },
//                plist_info = infojson,
//            )
            pmj
        }.toList()


    val tfile = File(cfgx.personal_work_dir, "tmp_vrepo_list.json")
    tfile.writeText(pmjs.toJsonStringPretty_fastjson2())
    return pmjs + yvmap.values

}