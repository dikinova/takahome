package com.takahome.server.p33download.user_data.bookmark

import com.dkn.common.acommon.SysBaseIfc
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.build_atsys_demo_jvm
import com.takahome.server.p30service.bookmark.FirefoxBookmarkParserParaIfc
import com.takahome.server.p30service.bookmark.parseFirefoxBookmark
import java.io.File


fun main() {

    AT3._app_profile = AT3.ProfileDev


    SysBaseIfc.curr = SysBaseIfc.build_atsys_demo_jvm()

    println("ok")


    val data = parseFirefoxBookmark(object : FirefoxBookmarkParserParaIfc {
        override val firefoxBookmarkFile: File
            //            get() = File("/media/f/UDIKIB/sw_local/firefox.json")
            get() {

                val zactt =
                    "/media/f/UDIKIB/general/learn/LearnKotlin/KMP2026/app/vlib/zetc/zac/Bookmark/firefox-bookmarks-21-2026-03-30.json".toFile()

                return zactt//.readText()

                val txf = "/media/d/dkadmin/MBS_Backup2T/_DISC_X_/etc2026".toFile()
                val dir = txf//File("/mnt/s/_DISC_S_/2025etc/prod_v100/data/")
                return dir.listFiles { f, fname -> fname.startsWith("tmp-bookmarks") && fname.endsWith("json") }
                    .sortedBy { it.name }
                    .last()//.readText()
//                return File("/media/f/UDIKIB/sw_local/bookmarks-2025-09-18.json").readText()
            }
        override val rootTitle: String?
            //            get() = "c-2024_ytb_r-0480"
            get() = "ytb"
    }, userStar = 3)

//    val xy = data.Res480bks.filter { "XAZM" in it.uri!! }
//    val y = data.Res480bks.filter { "MEHI" in it.uri!! }

    println("ok")
}

/*
/media/d/dkadmin/MBS_Backup2T/_DISC_X_/etc2026/tmp-bookmarks-2026-03-29.json
 */