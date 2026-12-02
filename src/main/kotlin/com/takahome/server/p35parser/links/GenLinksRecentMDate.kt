package com.takahome.server.p35parser.links

import com.dkn.common.acommon.NN
import com.dkn.jvm.ytbtool.parse_map_from_dirlike_name
import com.takahome.server.p35parser.*

class GenLinksRecentMDate() : IGenSoftLinks {
    val recentNdays = f_dates_Recent30Days()

    override fun handleEle(para: GenEle): GenResult {
        val udate = para.yij.upload_date!!

        val mdate = parse_map_from_dirlike_name(para.ymj.tmpSFIJ_N.file.parentFile.name)["ct"].NN("err22741")
            .replace("-", "")

        when {
            mdate !in recentNdays -> {
                return GenResult.empty
            }

            else -> {

                val nidx = (recentNdays.indexOf(mdate) + 0)//.padZeroStr(2)
                val nddir = "${para.links_dir}/RecentMDates/${alphabet[nidx]}$mdate"

                val tfile = para.targetMp4FilePath //?: ""

//                val lkname = if ("_au_" !in tfile) para.nname else "${para.nname}.m4a"

                val gr = GenResult(
                    slinks = listOf(
                        SoftLinkPojo(
                            target = tfile,
                            linkName = para.nnameWithIdPrefix,
                            linkParent = nddir,
                            addParent = true,
                        )
                    )
                )

                return gr

            }

        }
    }
}