package com.takahome.server.p30service.web

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.ytb.VideoActionType
import com.dkn.common.acommon.ytb.appCommon
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.appDirLayout
import io.javalin.http.Context
import java.io.File
import java.io.FileInputStream
import java.io.InputStream

fun route_m4s_venc_public(ctx: Context) {
    /*
    //                        向client发送redirect
//                    /takahome/public/files/venc_V1_3242423/video.mpd


    重定向之后的路径 也是需要在相同的路径下。mpd文件与m4s文件。

    此处不要用redirect
    因为要对数据进一步处理。

    有一些mpd的mimetype=video/webm
    然后生成的segment片段是webm扩展名。
    有一些是m4s


     */
    AT2.recordCnt(TakaServerLogEvent.v2422_PubM4sBegin)

    val yvid = ctx.pathParam("yvid")
    val filename = ctx.pathParam("segment")
    val actionstr = ctx.pathParam("action").NN("err41254")
    val action = VideoActionType.valueOf(actionstr)

    val tmpvideo_dir: File = appDirLayout.work_tmp_video_dir
    val dirpart = VideoServer.yv_video_action_dir_part(yvid, action = action.name)
    val mpdfile = File(tmpvideo_dir, "$dirpart/default.mpd")

    when {

        true -> {

            val file = File(mpdfile.parentFile, "$filename")
            var ctttype = "image/jpeg"
            ctttype = "video/iso.segment"
            ctx.contentType(ctttype)
            // 3. 高性能 Range Seek 写入（关键方法）
            var inputStream: InputStream = FileInputStream(file)
            inputStream = BitHandleInputStream(inputStream) { appCommon.routes.video_encode_byte(it, yvid) }
            ctx.writeSeekableStream(inputStream, ctttype, file.length())
        }

        else -> AT3.never()
    }


}