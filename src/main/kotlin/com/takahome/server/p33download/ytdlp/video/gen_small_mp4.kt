package com.takahome.server.p33download.ytdlp.video

import com.dkn.common.acommon.AT_fail
import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.NN
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsSequence
import com.dkn.jvm.ytbtool.parse_map_from_dirlike_name
import com.dkn.jvm.ytbtool.parse_yid_from_filename_by_最后一个正则匹配区域
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.jcommon.ffmpeg.FfprobeResult
import com.takahome.server.jcommon.ffmpeg.VideoStream
import com.takahome.server.jcommon.ffmpeg.toMediaStream
import com.takahome.server.p30service.pgsql.filesSeqSimple202609
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.jobs.inMillis
import java.io.File
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

fun fgen_small_mp4(dir: File) {
    /*
    扫描save dir
    找到mp4文件 其中名称中有分辨率信息
    然后在较高分辨率的情况下 生成同目录下的small mp4文件
        多个mp4文件 按照mtime升序排列

    该函数的执行设计上要求是单线程的。不需要考虑多线程问题。

    目前都要求在 veryslow executor中执行。

    _gen_r480_V1_s-abcxtuv[xxxxx].mp4

    同时生成 .ffpb.json文件
        附加在原始的mp4文件名称之后

     */

    val res_from_LMT = appPara.resolution_gen_small_from
    val res_to_LMT = appPara.resolution_gen_small_to
    val rtarget = res_to_LMT
    val FNKey = "r$rtarget"
    val Mp4VER = "V13"

    require(res_from_LMT in 300..1080) {
        "err44952 resolution_gen_small_from not in 300..1080"
    }
    require(
        res_to_LMT in 300..1080
                && res_from_LMT > res_to_LMT
    ) {
        "err35069 resolution_gen_small_to not in 300..1080"
    }

    val endTime = AtSys_now_ms + 30.minutes.inMillis

    val rootDir = dir

    val mp4files = filesSeqSimple202609(rootDir)
        .filter { (file, sfi) ->
            val oka = sfi.ext == ext_mp4
                    && !sfi.name.startsWith("_")
                    && "_s-" in sfi.name
            val okb by lazy {
                val h = sfi.name.asMp4nameParseHeaderPart()
                val m = parse_map_from_dirlike_name(h).NN("err99672 $file")

                if ("au" in m) {
                    //this mp4 file is audio only
                    return@lazy false
                }

                ATAssert(m["s"] != null && "x" in m["s"]!!) { "err89008 $file" }
                val res = m["s"]!!.split("x").map { it.toInt() }
                val res_min = res.min()

                return@lazy when {
                    res_min >= res_from_LMT -> true
                    else -> false
                }
            }
            val okc by lazy {
                //同目录下没有 r480 文件
                val cnt = file.parentFile.listFilesAsSequence()
                    .filter {
                        it.extension == ext_mp4
                                && it.name.takeWhile { it == '_' }.length == 1
                                && it.name.contains("_${FNKey}_")
                    }
                    .count()
                cnt == 0
            }

            oka && okb && okc

        }
        .let { ps ->
            /*
            20261007 开始设计是希望mtime升序排列。后来发现如果其中某文件编码错误，则将被卡死在这个文件上面。
                        于是改成随机排序。
                        对于这种情况，还可以设置对象缓存cache 设置24小时有效期，如此避免重复处理同一个文件。

            //.sortedBy { (f, s) -> s.mtime }

             */

            ps.shuffled()
        }
        .take(100)
        .toList()

    for ((mp4file, sfi) in mp4files) {
        if (AtSys_now_ms > endTime) {
            break
        }

        val start = AtSys_now_ms
        val msg_info = "${mp4file.length().WTS_} ${mp4file.parentFile}"

        AT2.recordCnt(
            TakaServerLogEvent.v2271_SaveGenSmallMp4 + "_Begin",
            t = true,
            msg = msg_info
        )

        val yvid = parse_yid_from_filename_by_最后一个正则匹配区域(mp4file.name)
            .NN("err26553").yvid

        val pdir = mp4file.parentFile

        val tfname = "__gen_tmp_${rtarget}_${Mp4VER}.mp4"
        val tfile = File(mp4file.parentFile, tfname)
        tfile.deleteIgnoreError()

        val logfile = File(mp4file.parentFile, "$tfname.log")
        logfile.deleteIgnoreError()

        val pr = FFMpegUtils.f_mp4_视频规范化为480p_av1_音频不变_不填充(
            inputfile = mp4file,
            outputfile = tfile,
            res = rtarget,
            logFile = logfile,
        )
        when {
            pr == null -> {
                AT_fail("err82610 $mp4file")
            }

            else -> {
            }
        }
        ATAssert(tfile.exists())

        //generate ffpb.json
        val ffpb_tfile = File(mp4file.parentFile, "$tfname.json")
        ffpb_tfile.deleteIgnoreError()
        ffpb_tfile.writeText(FFMpegUtils.ffprobe_info_json_str(tfile))
        ATAssert(ffpb_tfile.exists()) { "err16824" }

        val ffr = ktx_json_oneline.decodeFromString(
            FfprobeResult.serializer(), ffpb_tfile.readText()
        )

        //rename
        val res_str = ffr.video_resolution()
        val tgfname = "_gen_${FNKey}_${Mp4VER}_s-${res_str}_[${yvid}].mp4"
        val tgfile = File(mp4file.parentFile, tgfname)
        tfile.renameTo(tgfile)

        ffpb_tfile.renameTo(File(pdir, "$tgfname.ffpb.json"))

        AT2.recordCnt(
            TakaServerLogEvent.v2271_SaveGenSmallMp4 + "_End",
            t = true,
            msg = "${(AtSys_now_ms - start).milliseconds}, $msg_info"
        )
    }
}


fun FfprobeResult.video_resolution(): String {
    val sts = this.streams.asSequence()
        .mapNotNull { it.toMediaStream() }
        .toList()

    val vstr = sts.firstOrNull { it is VideoStream }
        .NN("err26553 no video stream") as VideoStream

    fun Int?.check(): Int {
        ATAssert(this != null) { "err90751" }
        ATAssert(this in 1..8 * 1024) { "err47702" }
        return this!!

    }

    val w = vstr.width.check()
    val h = vstr.height.check()

    val rstr = "${w}x${h}"

    return rstr
}


fun String.asMp4nameParseHeaderPart(): String {

    fun String.secondIndex(c: Char): Int {
        val str = this
        val index = str.indexOf(c, str.indexOf(c) + 1)
        ATAssert(index >= 0) { "err29574 $str" }
        return index
    }

    val str = this

    return this.reversed()
        .let { rs ->
            val i = rs.secondIndex('[')
            rs.substring(i + 1)
        }
//        .substringAfterLast("[") //exclude [
        .reversed()
        .also {
            ATAssert(it.isNotEmpty()) { "err22886 $str" }
        }
}