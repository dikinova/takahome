package com.takahome.server.p30service.web.etc

import io.javalin.Javalin
import io.javalin.http.Context
import io.javalin.http.HttpStatus
import java.io.File
import java.io.FileInputStream
import java.io.InputStream

fun fdemo_main() {
   val app = Javalin.create().start(8080)

   app.get(
       "/download/video/{filename}",
       LCB@{ ctx: Context ->
           val filename = ctx.pathParam("filename")
           val file = File("/path/to/videos/" + filename)

           if (!file.exists()) {
               ctx.status(HttpStatus.NOT_FOUND).result("Video not found")
               return@LCB
           }

           // 1. 设置 Content-Type 为 mp4
           ctx.contentType("video/mp4")

           // 2. 如果是强制弹出“下载保存”框而非在线播放，取消下面这行的注释：
           // ctx.header("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");

           // 3. 高性能 Range Seek 写入（关键方法）
           val inputStream: InputStream = FileInputStream(file)
           ctx.writeSeekableStream(inputStream, "video/mp4", file.length())
       })
}