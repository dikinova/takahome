package com.dkn.z_taka_etc.p42etc

import com.dkn.common.acommon.EDatasourceType
import com.dkn.common.acommon.EUserResItem
import com.dkn.dkmp.etc.BmkTag
import com.dkn.dkmp.etc.FFBookMarkItem
import com.takahome.server.jcommon.MyGuidJava
import com.takahome.server.jcommon.UserResItemJava
import com.takahome.server.p30service.bookmark.FirefoxBookmarkParserParaIfc
import com.takahome.server.p30service.etc.app_work_data_dir
import com.takahome.server.p33download.user_data.bookmark.FFBKData
import com.takahome.server.p33download.user_data.bookmark.etc.OLDFirefoxBookmarkServiceIfc
import com.takahome.server.p33download.user_data.bookmark.etc.list_ffbk_files
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import java.io.File

fun parse_firefox_bookmarks(cfg: ConfigUnknownCIfc): OLDFirefoxBookmarkServiceIfc {

    val data: FFBKData =
        parse_ffbkOLD(object :
            FirefoxBookmarkParserParaIfc {
            override val personalWorkDir: File?
                get() = if (cfg.firefox_bookmark_writefile) cfg.work_dir else null
            override val firefoxBookmarkFile: File?
                get() {
                    return list_ffbk_files(app_work_data_dir())
                        .lastOrNull()//?.readText()
                }
        })


    val ytbas = data.all
    val ytball = data.all

    val (L5, L4, L3, L2) = listOf(data.L5bks, data.L4bks, data.L3bks, data.L2bks)

    fun toresitem(fbi: FFBookMarkItem): UserResItemJava {

        val pre_tag = when {
            fbi in L5 -> "LL5"
            fbi in L4 -> "LL4"
            fbi in L3 -> "LL3"
            fbi in L2 -> "LL2"
            else -> ""
        }

        val tags = listOf(pre_tag, fbi.tags).joinToString(",").trim()

        val urit = UserResItemJava(
            mtime = 0,// file.lastModified(),
            guid = MyGuidJava.fromFF(fbi.guid!!),//"ff-${fbi.guid}",
            title = fbi.title ?: "",
            datasource = EDatasourceType.firefox_bookmark,
            type = EUserResItem.url,
//        children = TODO(),
            url = fbi.ytburl!!,
            yvid = fbi.tmpYtbItem!!.ytbid!!,
//        ychannel = TODO(),
//        ychannel_id = TODO(),
//        ui_order = TODO(),
            tags = tags,
//                keywords = "$pre_tag " + fbi.tags,
//        tags = TODO(),
//        typeCode = TODO(),
        ).apply {
//                md_ctt = mdctt
            zff_bmk = fbi
        }

        return urit
    }

    val all_uri_items = ytbas.map { toresitem(it) }
    val ytb_all_map = ytball.map { Pair(it.tmpYtbItem!!.ytbid!!, it) }.toMap()

    ytb_all_map.values.forEach { it.tmpYtbItem = null; it.tmpIdx = 0 }


    val _all_tags = all_uri_items.map { it.tag_list() }
        .flatten()
        .asSequence()
        .map { BmkTag(it) }
        .toSet()
        .toList()

    return object : OLDFirefoxBookmarkServiceIfc {
        override fun getitem(yvid: String): FFBookMarkItem? {
            return ytb_all_map.get(yvid)
        }

        override val all_url_items: List<UserResItemJava>
            get() = all_uri_items
        override val all_tags: List<BmkTag>
            get() = _all_tags
        override val L5bks: Set<FFBookMarkItem>
            get() = L5
        override val L4bks: Set<FFBookMarkItem>
            get() = L4
        override val L3bks: Set<FFBookMarkItem>
            get() = L3
        override val L2bks: Set<FFBookMarkItem>
            get() = L2
    }


}