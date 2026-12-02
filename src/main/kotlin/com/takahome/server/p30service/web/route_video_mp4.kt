package com.takahome.server.p30service.web

import com.dkn.common.acommon.log_info
import com.dkn.jvm.ytbtool.YtbIdJava
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc
import io.javalin.http.Context
import io.javalin.http.HttpStatus
import java.io.FileInputStream
import java.io.InputStream

fun route_video_mp4(ctx: Context) {
//    val cserv by lazy { ICommonService.current }
//    val rserv = app_ctx.repo_service_old

    val yvid = ctx.pathParam("yvid")

    val pgrepo = PgSqlRepoIfc.curr

    val file = pgrepo.file_mp4(YtbIdJava(yvid))

    val err: String? = when {
//        cserv.fileQueryer == null -> "Err95900_noinfo"
        file == null -> "Err65193_nofile"
        !file.exists() -> "Err52753_notexists $file"
        else -> null

    }

    when {

        err != null -> {
            val msg = "Video not found $err"
            log_info("step31783 $msg")
            ctx.status(HttpStatus.NOT_FOUND).result(msg)
        }

        else -> {

            // 1. 设置 Content-Type 为 mp4
            ctx.contentType("video/mp4")

            // 2. 如果是强制弹出“下载保存”框而非在线播放，取消下面这行的注释：
            // ctx.header("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");

            // 3. 高性能 Range Seek 写入（关键方法）
            val inputStream: InputStream = FileInputStream(file)
            ctx.writeSeekableStream(inputStream, "video/mp4", file!!.length())

        }
    }
}