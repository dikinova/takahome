package com.takahome.server.p35parser.links

import com.dkn.common.acommon.NN
import com.dkn.jvm.bcommon.assure_dir_exists
import com.dkn.jvm.bcommon.assure_file_exists
import com.dkn.jvm.ytbtool.to_normalized_filename_v2026
import com.dkn.z_taka_etc1.p42etc.old.ChanMap
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p33download.pojo.ChanId.Companion.toChanId
import com.takahome.server.p33download.user_data.parser.parse_CListMD_file
import com.takahome.server.p35parser.GenEle
import com.takahome.server.p35parser.GenResult
import com.takahome.server.p35parser.IGenSoftLinks
import com.takahome.server.p35parser.SoftLinkPojo
import java.io.File

class GenLinksAllCustomeChans(val filePath: String) : IGenSoftLinks {

    val chanmap: ChanMap by lazy { //
        val userDir = AppDirLayout.curr.list_user_dir_last().assure_dir_exists()
        val clistfname = filePath// "channel_phrase_M.clist.md"
        val clistfile = File(userDir, clistfname).assure_file_exists()
        val chanmap = parse_CListMD_file(clistfile)
        chanmap
    }

    override fun handleEle(para: GenEle): GenResult {
        val udate = para.yij.upload_date!!
        val links_dir = para.links_dir
        val yij = para.yij
        val ymj = para.ymj
        val nname = para.nname
        val index = para.index

        val chanid = yij.channel_id.NN("err34671")

        if (chanid.toChanId() !in chanmap) {
            return GenResult.empty
        }

        val chantitle = yij.channel.orEmpty().to_normalized_filename_v2026().take(25)


        val chan_dir = "$links_dir/etc/${File(filePath).name}/$chantitle - [${chanid}]"

        val gr = GenResult(
            slinks = listOf(
                SoftLinkPojo(
                    target = para.targetMp4FilePath,// para.ymj.tmpSFIJ_N.file.absolutePath,
                    linkName = para.nname,// "$chan_dir/${para.nname}",
                    linkParent = chan_dir,
                    addParent = true,
                ),


                )
        )


        return gr

    }
}