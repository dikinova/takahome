package com.dkn.z_taka_etc1.p42etc

import com.dkn.common.acommon.ytb.to_yid_original
import com.dkn.jvm.bcommon.file.MyFileUtil
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.toMd5HexStringLower
import com.dkn.jvm.ytbtool.MyCoreIndex
import com.takahome.server.jcommon.UserResItemJava
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import java.io.File

fun fimport_导入用户个人目录下主文档数据(cfg: ConfigUnknownCIfc): List<UserResItemJava> {
    val mci: MyCoreIndex = f_mycoreindex(cfg = cfg)

    assert(mci.sfs.all { it.file_ctt != null })

    val urits = mci.sfs.asSequence()
        .filter { it.name.endsWith(fname_ends_mainmd) }
        .map {
            f_parse_uri_from_mainmd_file(
                it.file,
                it.file_ctt!!.decodeToString(throwOnInvalidSequence = true).trim()
            )
        }
        .toList()

    L维护个人数据中的视频主文档@ run {
        /*
        pwork/videos下的所有目录 移动到标准目录下


         */
        log2_debug("step7791")

        val vdir = File(cfg.personal_work_dir, "videos")
        vdir.walkTopDown()
            .filter { it.isDirectory && it.name.startsWith("ytbid-") }
            .forEach { yvdir ->
                return@forEach
                val yvid = yvdir.name.drop("ytbid-".length).to_yid_original()
                val pta = yvid.toMd5HexStringLower().take(3)
//                yvid.to_yvideo_dir(cfg)
                val tvdir = File(vdir, "$pta/${yvdir.name}")
                if (tvdir != yvdir) {
                    MyFileUtil.moveDirectory(yvdir, tvdir)
                }

            }


    }

    return urits
}