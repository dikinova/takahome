package com.takahome.server.p30service.web

import com.dkn.common.acommon.NN
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.listSequence_WalkAllFilesAndDirs
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.github.houbb.heaven.util.util.RandomUtil
import com.takahome.server.jcommon.etc.SymlinkChecker
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.web.html.GenCtxIfc
import com.takahome.server.p30service.web.html.page_local_videos_html
import com.takahome.server.p35parser.search.gen.IGenYtbIFrame
import java.io.File

fun page_videos_index_html(root: File) {
    /*
    遍历 目录
    对于符合条件的目录
    生成 index2.html文件

     */

    fun f_match_mp4(f: File): Boolean {
        return f.name.endsWith(".mp4") && SymlinkChecker.isSymlinkToMp4(f)
    }

    var cnt = 0

    val daystr = AT3.dt_datetime_str_logger(precision = "d", noColon = true)
    root.listSequence_WalkAllFilesAndDirs()
        .filter { it.isDirectory }
        .forEach { dir ->
            val mp4files = dir.listFilesAsList().filter { f_match_mp4(it) }
                .sortedBy { it.name }

            if (mp4files.isEmpty()) return@forEach

            val yvids = mp4files.map { f: File ->
                parseYtbItemFromStrLine(f.absolutePath)
                    .NN { "err68758 ${f}" }
                    .ytbid.NN("err73313 $f").toYtbIdJava()
            }

            val html = page_local_videos_html(IGenYtbIFrame.fromYtbId(yvids), GenCtxIfc.all_false_a)

            if (true) {
                val fnp = RandomUtil.randomChar(15)
                val lktarget = File(appDirLayout.ytb_video_data_html, "$fnp.html")
//                lktarget.parentFile.makedirs_if_not_exist()
                lktarget.writeText(html)
                val lkf = File(dir, "index.html")
                f_create_softlink(lkf, lktarget)
            }

            if (false) {
                File(dir, "index.html").writeText(html)
            }

            if (cnt % 1000 == 0) {
                appLogger.info("step70739 gen index html $cnt")
            }

            cnt += 1

            // 2. 读取软链接指向的“目标路径”KK
            // Files.readSymbolicLink 会返回实际的目标 Path
//            val realPath = Files.readSymbolicLink(path)


        }

    appLogger.info("step70739 gen index html end $cnt")

}