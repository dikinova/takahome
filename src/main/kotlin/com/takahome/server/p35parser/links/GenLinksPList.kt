package com.takahome.server.p35parser.links

import com.dkn.common.acommon.splitLinesSimple2025aTextPreprocessor
import com.dkn.dkmp.ytb.pojo.PListMeta
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.dkn.jvm.ytbtool.to_normalized_filename_v2026
import com.takahome.server.p35parser.GenEle
import com.takahome.server.p35parser.GenResult
import com.takahome.server.p35parser.IGenSoftLinks
import com.takahome.server.p35parser.SoftLinkPojo
import com.takahome.server.p35parser.meili.app_meili_search_service


fun f_plist_linksGenerator(): Sequence<IGenSoftLinks> {
    val pyids = """
        
PL0A0C8CFFE9712B76

PL2C2469F457D08874

PL8D95DEA9B7DFE825        
        
    """.trimIndent()
        .splitLinesSimple2025aTextPreprocessor()
        .toSet()


    return app_meili_search_service.listAllYtbPList()
        .filter { true || it.id in pyids }
        .map { GenLinksPList(it) }


}

val pyid_aaa by lazy {
    """
PL0A0C8CFFE9712B76
        
    """.trimIndent()
        .splitLinesSimple2025aTextPreprocessor()
        .first()

}

class GenLinksPList(val plm: PListMeta) : IGenSoftLinks {
    val pvids: List<String> by lazy {
        app_meili_search_service.getVideosInPList(plm.id.toYtbIdJava()).map { it.id }.toList()
    }

    val plist_title by lazy { plm.title.take(50).to_normalized_filename_v2026() }

    override fun handleEle(para: GenEle): GenResult {
        val udate = para.yij.upload_date!!
        val links_dir = para.links_dir
        val yij = para.yij
        val ymj = para.ymj
        val nname = para.nname
        val index = para.index

        val vidx = pvids.indexOf(yij.id)
        when {
            vidx == -1 -> return GenResult.empty

            else -> {
                val ddir = "$links_dir/z_all_lists/${plist_title}_[${plm.id}]"
                val gr = GenResult(
                    slinks = listOf(
                        SoftLinkPojo(
                            target = para.targetMp4FilePath,// para.ymj.tmpSFIJ_N.file.absolutePath,
                            linkName = para.nname,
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