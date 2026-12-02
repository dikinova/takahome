package com.takahome.server.p35parser.links

import com.dkn.jvm.ccommon.padZeroStr
import com.takahome.server.p33download.starter.edu2026.f_edu2026_data
import com.takahome.server.p35parser.GenEle
import com.takahome.server.p35parser.GenResult
import com.takahome.server.p35parser.IGenSoftLinks
import com.takahome.server.p35parser.SoftLinkPojo

class GenLinksEdu2026() : IGenSoftLinks {
    val yids: List<String> = f_edu2026_data().map { it.ytbid!! }
    val yidset = yids.toSet()

    override fun handleEle(para: GenEle): GenResult {
        val udate = para.yij.upload_date!!
        val links_dir = para.links_dir
        val yij = para.yij

        when {
            yij.id !in yidset -> return GenResult.empty
            else -> {
                //用这个前缀来记录和保留vid在原始vlist文件中的顺序。在展示的时候会按照这个顺序来排序。
                val linkname = yids.indexOf(yij.id).padZeroStr(n = 4) + "-" + para.nnameWithIdPrefix
                val ddir = "$links_dir/etc/edu2026_video480"
                val gr = GenResult(
                    slinks = listOf(
                        SoftLinkPojo(
                            target = para.targetMp4FilePath,// para.ymj.tmpSFIJ_N.file.absolutePath,
                            linkName = linkname,// "$chan_dir/${para.nname}",
                            linkParent = ddir,
                            addParent = true,
                        ),
                    )
                )
                return gr
            }
        }
    }
}