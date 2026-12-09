package com.takahome.server.p33download.zetc.tool

import com.dkn.jvm.bcommon.log2_info
import com.dkn.z_taka_etc.TTSLib.gen_tts_m4a_audio_file
import com.dkn.z_taka_etc.p42etc.WebServer
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.main.mainInitPreparationCommon
import com.takahome.server.p30service.pgsql.InitCommonParaIfc
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.video.videoDownloadSingleSimpleA
import com.takahome.server.p33download.zetc.channel_tool.app_prepare_for_test
import java.io.File


/*
这个类是方便在IDEA gui工具中直接启动程序来调试或者运行测试程序。

 */
suspend fun main() {

    app_prepare_for_test()

    if (false) {

//        prepare_for_main_demo()

        YtdlpDownloaderIfc.default().videoDownloadSingleSimpleA(
            yvid = "ARSyVU345Rs",
            ytb_resolution = "1080",
//            autoCleanDownloadedAfter = false,
        )
    }

    if (false) {
        val f =
            File("/mnt/p/_tmp_/[NA]-1984 - Videobook \uD83C\uDFA7 Audiobook with Scrolling Text \uD83D\uDCD6.[YErkzhsdtNI].mp4")
        val outf = File(f.parentFile, "output.mp4")
        FFMpegUtils.f_loudnorm_音频响度规范化(input_file = f, output_file = outf)


    }

    if (false) {
        gen_tts_m4a_audio_file("102")
        gen_tts_m4a_audio_file("The Little Prince part 123")
        gen_tts_m4a_audio_file("大家好红楼梦 Book x part 123")
        gen_tts_m4a_audio_file("红楼诗词-凯叔念诵 钱儿学诗词242")
        gen_tts_m4a_audio_file("date 1th, number is 12, id is a b c d f, begin play")
        gen_tts_m4a_audio_file("video start, upload, january 1, 2020, number, 12 23, id, eigh B C D F , over")
    }

    if (true) {

        mainInitPreparationCommon(InitCommonParaIfc.allfalse)

        WebServer.start_webserver_Javalin()

    }

    log2_info("end all ok")

}