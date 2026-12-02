package com.takahome.server.p35parser.links

import com.takahome.server.p35parser.*

class GenLinksRecentUDate() : IGenSoftLinks {
    val recentNDays = f_dates_Recent30Days()

    override fun handleEle(para: GenEle): GenResult {
        val udate = para.yij.upload_date!!

        when {
            udate !in recentNDays -> {
                return GenResult.empty
            }

            else -> {
                val nidx = (recentNDays.indexOf(udate) + 0)//.padZeroStr(2)
                val nddir = "${para.links_dir}/RecentUDates/${alphabet[nidx]}$udate"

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