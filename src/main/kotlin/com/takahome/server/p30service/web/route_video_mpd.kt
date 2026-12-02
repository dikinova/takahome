package com.takahome.server.p30service.web

//import com.dkn.common.acommon.ytb.bitesReversal
import com.dkn.common.acommon.AT_fail
import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.NN
import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.ytb.VideoActionType
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.YtbIdJava
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc
import io.javalin.http.Context
import org.apache.commons.io.FileUtils
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import kotlin.concurrent.thread
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds


class VideoEncRunner {

    init {
        thread(start = true, isDaemon = true) {
            innerRun()
        }
    }

    data class JItem(val yvid: String, val dt: Long, val job: Runnable)

    val jobs = mutableListOf<JItem>()

    private fun innerRun() {
        while (true) {
            thread_sleep(1.seconds)
            val item: JItem? = synchronized(this@VideoEncRunner) {
                when {
                    jobs.isEmpty() -> null
                    else -> jobs.removeAt(0)
                }
            }

            if (item != null) {
                item.job.run()
            }
        }


    }

    @Synchronized
    fun add_job(yvid: String, cb: () -> Unit): Boolean {
        val N = 3
        when {
            jobs.size >= N -> return false
            jobs.count { it.yvid == yvid } > 0 -> return false
            else -> {
                jobs.add(JItem(yvid, AtSys_now_ms) { cb() })
                return true
            }
        }
    }

    companion object {
        val curr by lazy { VideoEncRunner() }
    }
}

fun route_video_mpd_public(ctx: Context) {

    /*

 [yvid].mp4.venc文件如果不存在 则生成该文件
 [xxxxx].mp4.venc

 ffmpeg ...

 断言文件存在

 返回该文件数据

 ts web开发中
 向某个mpd文件的url发送get请求
 如果文件存在，而正常返回文件数据（是xml数据）
 如果文件不存在，该请求返回 字符串 wait
 如何写这个过程的代码



 */

    AT2.recordCnt(TakaServerLogEvent.v2250_WebVideoEncodedBegin)


    val yvid = ctx.pathParam("yvid")
    val actionstr = ctx.pathParam("action").NN("err66124")

    val actype = VideoActionType.valueOf(actionstr)

//    val rserv = app_ctx.repo_service_old
    val work_tmp_video_dir: File = appDirLayout.work_tmp_video_dir


    val dirPart = VideoServer.yv_video_action_dir_part(yvid, actype.name)

//        when {
//        action == null -> VideoServer.yv_venc_dir_part(yvid)
//        action == "audio" -> VideoServer.yv_venc_dir_part(yvid)
//        else -> AT3.never()
//    }

    val mpdfile = File(work_tmp_video_dir, "$dirPart/default.mpd")

    fun f_response_file() {
        val file = mpdfile
        var ctttype = "image/jpeg"
        ctttype = "application/dash+xml"
        ctx.contentType(ctttype)

        var inputStream: InputStream = FileInputStream(file)
        ctx.writeSeekableStream(inputStream, ctttype, file.length())
    }

    if (mpdfile.exists()) {
        f_response_file()
        return
    }

    VideoEncRunner.curr.add_job(yvid) {

        val GetMp4File = PgSqlRepoIfc.curr

        val mp4file: File = GetMp4File.file_mp4(YtbIdJava(yvid)).NN("warn20849")
        //rserv.file_mp4(YtbIdJava(yvid)).NN("warn69062")

        if (mpdfile.exists()) {
            return@add_job
        }

        if (!mpdfile.exists()) {

            /*
            在files下面创建 tmp子目录。处理完成之后 将目录重命名即可。清空tmp子目录。

            对mp4文件进行编码
            日志中记录编码时间

            生成 mpd文件 m4s文件

            /work/tmp/files/venc_V1_12323123
            32424234.mpd
            **.m4s
            ...
             */

            //该目录是全局性质的。因为只有一个线程串行执行，所以不会存在干扰情况。
            val tmpdir = File(work_tmp_video_dir, "tmp").makedirsIfNotExist()
            FileUtils.cleanDirectory(tmpdir)

            val fmp4file = File(tmpdir, "fmp4_${yvid}.mp4")
            val tmpmpd = File(tmpdir, mpdfile.name)

            var srcfile: File = fmp4file

            val VER = 2
            when (VER) {
                2 -> {
                    srcfile = mp4file
                }

                1 -> {
                    val startms = AtSys_now_ms
                    //转换功能
                    FFMpegUtils.f转换为FMP4格式2026A(inputfile = mp4file, outputfile = fmp4file)
                        ?: AT_fail("err55129")
                    val endms = AtSys_now_ms
                    log_info("step43207 use time: ${(endms - startms).milliseconds}")
                }

                0 -> {
                    FileUtils.copyFile(mp4file, fmp4file)
                }
            }

            FFMpegUtils.f生成mpd文件m4s文件2026A(
                srcfile, tmpmpd,
                onlyAudio = if (actype == VideoActionType.audio) true else false
            )
                ?: AT_fail("err18173")

            tmpdir.listFilesAsList().let { fs ->
                ATAssert(fs.count { it.name.endsWith(".mpd") } == 1) { "err45481" }
                ATAssert(fs.count { it.name.endsWith(".m4s") } >= 1) { "err16973" }
            }

            fmp4file.deleteIgnoreError()

            mpdfile.parentFile.parentFile.mkdirs()
            tmpdir.renameTo(mpdfile.parentFile)
            ATAssert(mpdfile.exists()) { "err25396" }

        }
    }

    ctx.status(404)
    ctx.result("wait for file $AtSys_now_ms $mpdfile")
}


/*
        // 2. 如果是强制弹出“下载保存”框而非在线播放，取消下面这行的注释：
        // ctx.header("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
        // 3. 高性能 Range Seek 写入（关键方法）

 */

