package com.takahome.server.p30service.web

import com.dkn.common.acommon.size_1KB
import com.dkn.common.acommon.ytb.appCommon
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc
import com.takahome.server.p33download.appCtx
import io.javalin.http.Context
import java.io.File
import java.io.FileInputStream
import java.io.InputStream

fun route_video_webp(ctx: Context, encodedFlag: Boolean = false) {
    /*
 增加一个video 封面的api
    通过classpath写入临时文件。
    直接找到图片返回
    否则返回临时图片。
        vrwN9hZHRJs 或者执行用这个照片

 */

    val rserv = appCtx.repo_service_old
    val yvid = ctx.pathParam("yvid")

    val pgrepo = PgSqlRepoIfc.curr

    val videoDir = appDirLayout.app_index_video_dir_byId(yvid)

    val smallWebp: File? by lazy {
        videoDir.listFilesAsList()
            .asSequence()
            .filter { it.name.endsWith(".webp") && it.length() < size_1KB * 111 }
            .sortedBy { it.length() }
            .firstOrNull()
    }

    val webp: File = smallWebp
        ?: run {
            val mp4file = pgrepo.file_mp4(yvid.toYtbIdJava()) ?: return@run null
            val webp = mp4file.parentFile.findSmallWebp() ?: return@run null
            webp
        }
        ?: VideoServer.DemoWebPFile

    when {
        true -> {
            val file = webp
            ctx.contentType("image/webp")
            // 2. 如果是强制弹出“下载保存”框而非在线播放，取消下面这行的注释：
            // ctx.header("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
            // 3. 高性能 Range Seek 写入（关键方法）
            var inputStream: InputStream = FileInputStream(file)
            if (encodedFlag) {
                inputStream = BitHandleInputStream(inputStream) { appCommon.routes.video_encode_byte(it, yvid) }
            }
            ctx.writeSeekableStream(inputStream, "image/webp", file.length())
        }

        else -> AT3.never()
    }


}