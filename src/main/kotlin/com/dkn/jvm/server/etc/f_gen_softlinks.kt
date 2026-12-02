package com.dkn.jvm.server.etc

import com.dkn.common.acommon.log_info
import com.dkn.dkmp.ytb.UserResItem
import com.dkn.jvm.bcommon.dk_retry_catch_exception
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.jvm.ytbtool.to_normalized_filename_v2026
import com.dkn.z_taka_etc1.p42etc.filemp4_to_userresitem
import com.takahome.server.p30service.etc.app_work_links_dir
import com.takahome.server.p33download.appCtx
import java.io.File

fun f_gen_softlinks(goodMp4Files: Set<YtbRepoDItem>) {
    val ddir = app_work_links_dir()// ?: return// File("/home/dkadmin/tmpd")

    log_info("step41734 gen softlinks start")

    val dev_dt_limit = appCtx.dev100_datetimelimit// dateToEpochMillis("2024-12-31")

    val lstb: List<UserResItem> = goodMp4Files.asSequence()
        .filter { it.sfi.mtime <= dev_dt_limit }
        .sortedBy { it.sfi.path }
        .distinctBy { it.sfi.name }//文件名称重复的mp4 暂时去掉。
        .take(55)//todo
        .map { filemp4_to_userresitem(it) }
        .toList()

    fun UserResItem.xmpfile() = File(this.file.parentFile, "${this.file.name}.xmp")

    /*
    对不存在xmp文件的情况 生成xmp文件
     */
    fun fgen_xmpfile(urit: UserResItem) {
//        val ufile = urit.file/
        val xmpfile = urit.xmpfile()// File(ufile.parentFile, "${ufile.name}.xmp")

        if (false && xmpfile.exists()) return

        // 创建操作对象，包含要更新的字段
        val operation = XmpDataOperation(
            description = "这是一个测试视频，拍摄于云南大理",
            description_lang = "zh-CN",
            createDate = "2026-03-17T14:30:00+08:00",
            tags = listOf(
                "地点",
                "地点/国内",
                "地点/国内/云南",
                "地点/国内/云南/大理",
                "活动",
                "活动/旅行"
            ),
            rating = 4
        )

        // 执行更新
        XmpDataOperation.update_xmp_file(xmpfile, operation)


    }

    lstb.forEach {

        dk_retry_catch_exception(
            n = 1,
            wait_ms = 0,
            log_msg = "writexmp",
        ) {
            fgen_xmpfile(it)

        }

    }
    log_info("step74269")

    val links: List<SoftLinkCmd> = lstb.map { urit ->

        val channame = urit.info_json?.channel ?: "Unknown"
        val chanid = urit.info_json?.channel_id ?: "0"


        val channel_lmt = 50
        var chan_title = ("${chanid.take(10)}-${channame.take(channel_lmt)}")
//        val chanid = urit.info_jsonN.id

        chan_title = chan_title.to_normalized_filename_v2026()

        val link_file_name = urit.file.name.to_normalized_filename_v2026()

        val linkPath = "music/$chan_title/$link_file_name"
        val targetPath = urit.path!!
        val readOnly = true
        val lnkMp4 = SoftLinkCmd(linkPath, targetPath, readOnly = readOnly)

        val lnkXmp = when {
            urit.xmpfile().exists() -> {

                assert(urit.xmpfile().exists()) { "err47279" }
                val lnkXmp = SoftLinkCmd(
                    linkPath = "music/$chan_title/${link_file_name}.xmp",
                    targetPath = urit.xmpfile().path,
                    readOnly = false,
                )
                lnkXmp
            }

            else -> null
        }

        listOf(lnkMp4, lnkXmp)
    }
        .flatten()
        .filterNotNull()

    log_info("step54457 size:${links.size}")

    f_build_softlinks(ddir, links)



    log_info("step92776 gen softlinks end")
}