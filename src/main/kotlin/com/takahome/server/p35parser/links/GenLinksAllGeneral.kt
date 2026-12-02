package com.takahome.server.p35parser.links

import com.dkn.common.acommon.NN
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.dkn.jvm.ytbtool.to_normalized_filename_v2026
import com.takahome.server.p30service.web.compo.asEpochMillisToLocalDateTime
import com.takahome.server.p35parser.*


inline val GenEle.targetMp4FilePath: String?
    get() = this.getMp4file.file_mp4(yij.id!!.toYtbIdJava())
        ?.absolutePath

class GenLinksAllGeneral() : IGenSoftLinks {

    override fun handleEle(para: GenEle): GenResult {
        val udate = para.yij.upload_date!!
        val links_dir = para.links_dir
        val yij = para.yij
        val ymj = para.ymj
        val nname = para.nname
        val index = para.index

        val chanid = yij.channel_id.NN("err34671")
        val chantitle = yij.channel.orEmpty().to_normalized_filename_v2026().take(25)

        /*
http://xxx:xx/ytb_video/z_all_videos/xy/x2342342423y/
    ./x2342342423y.mp4
 */
        val avd = ytbid_findLeftmostAndRightmostMatches_lower(yij.id!!).let { "${it.first}${it.second}".lowercase() }
        val all_videos_dir = "$links_dir/z_all_videos/$avd/[${yij.id}]"
        val avd_fname = "[${yij.id}].mp4"

        val chan_dir = "$links_dir/etc/ZC频道/$chantitle - [${chanid}]"

        val dtlen1 = "202401"
        val date_dir = "$links_dir/etc/ZU上传日期-按月/${udate.take(dtlen1.length)}"

        val dtlen = "2024-01"
        val mtimedate = ymj.tmpSFIJ_N.mtime.asEpochMillisToLocalDateTime()
            .toString().take(dtlen.length)
        val mtime_dir = "$links_dir/etc/ZD下载日期-按月/${mtimedate}"

        val mp4file = para.targetMp4FilePath

        val gr = GenResult(
            slinks = listOf(
                SoftLinkPojo(
                    target = mp4file,
                    linkName = avd_fname,
                    linkParent = all_videos_dir,
                    addParent = true,
                ),
                if (false) SoftLinkPojo(
                    target = mp4file,
                    linkName = para.nnameWithIdPrefix,
                    linkParent = chan_dir,
                    addParent = true,
                ) else null,
                SoftLinkPojo(
                    target = mp4file,
                    linkName = para.nnameWithIdPrefix,
                    linkParent = date_dir,
                    addParent = true,
                ),
                SoftLinkPojo(
                    target = mp4file,
                    linkName = para.nnameWithIdPrefix,
                    linkParent = mtime_dir,
                    addParent = true,
                )
            )
        )
        return gr
    }
}
