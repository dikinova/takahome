package com.takahome.server.p33download.ytdlp.video

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.NN
import com.dkn.common.acommon.alsoAssure
import com.dkn.common.acommon.log_info
import com.dkn.dkmp.ytb.ext_webp
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.dk_retry_catch_exception
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.log2_trace
import com.dkn.jvm.bcommon.old.Md5Base32Example
import com.dkn.jvm.bcommon.to_SimpleFileItemJava
import com.dkn.jvm.ccommon.etc.StringResult
import com.dkn.jvm.ccommon.learn_java.CodecMD5
import com.dkn.jvm.ccommon.withThousandSeparator
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.*
import com.dkn.jvm.ytbtool.YtbInfoJsonJava.Companion.to_video_ytbdownload_infojson_file
import com.dkn.jvm.ytbtool.download.DownResult
import com.dkn.jvm.ytbtool.download.VideoParaIfc
import com.dkn.jvm.ytbtool.download.cmdRunnerDefault
import com.dkn.z_taka_etc1.p42etc.AutoGenPrefix
import com.dkn.z_taka_etc1.p42etc.YtbRepoBag
import com.github.houbb.heaven.util.util.RandomUtil
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils.Companion.run_process_b
import com.takahome.server.jcommon.ffmpeg.ext_m4a
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.config.AppConfigJson.Companion.user_json_pretty
import com.takahome.server.p33download.etc.gen_small_webp
import org.apache.commons.codec.digest.DigestUtils
import java.io.File


fun ytbDownloadVideoHandleAndCheckOk(
    req: VideoParaIfc,
    dr: DownResult
): Pair<Boolean, String?> {
    return video_check(req, dr)

}


private fun video_check(
    req: VideoParaIfc,
    dr: DownResult
): Pair<Boolean, String?> {
    fun iprint_debug(s: String) = dr.print_debug!!(s)
    fun String.also_append_dlog(): String {
        iprint_debug(this)
        return this
    }

    run L下载进程是否返回错误@{
        /*
        20260818 不知道为什么以前没有检查这个返回值？ 现在添加上这个检查。这个检查应该在最前面
         */
        if (dr.rcode != 0) {
            val msg = "step44822 unknown error rcode ${dr.rcode}."
            return@video_check Pair(false, msg)
        }
    }

    run L校验全部文件是可以正常读取的@{
        """
    不知为何 此处下载的文件极低概率会出现无法读取的情况。也许是下载工具 ytdlp 本身的问题？
    此处对文件内容进行读取，用来检验下载文件是否可以被正确读取。
    确保其中的所有文件都是可正常读取的
    暂停时间3秒 是为了防止有时候网络比较慢，等待数据都准备好？
    """
        val VER = 2
        when (VER) {

            2 -> {
                val md5ok = dk_retry_catch_exception(
                    n = 10,
                    wait_ms = 1000 * 60,
                    log_msg = "step21457 wait md5 ready",
                ) {
                    val fmd5s = req.listSubdirFiles()
                        .map { f ->
                            val r = f.inputStream().use { ins ->
                                DigestUtils.md5Hex(ins)!!
                            }
                            log2_trace("step65810 file cal md5 ok. file:$f")
                            r
                        }
                    val allsize = req.listSubdirFiles().sumOf { it.length() }
                    log_info("step29723 calculate files hash ok. files:${fmd5s.size} allsize:${allsize.withThousandSeparator()}".also_append_dlog())
                }

                if (!md5ok) {
                    val msg = "warn45042 md5 error. ${req.yvid}"
                    AT2.recordCnt(TakaServerLogEvent.v2140_DownVideoGenMd5Error)
                    return@video_check Pair(
                        false,
                        TakaServerLogEvent.v2140_DownVideoGenMd5Error.name
                    )
                }

            }

            1 -> {
                /*
                读出文件出错 似乎跟nio有关？ 因为这是使用的共享存储 猜测兼容性存在问题？
                并不是这个函数有问题。后来发现 其实两个方法都是会有同样的错误的。
                java.nio.file.FileSystemException:

                 */
                AT3.unsupported()
            }


        }
    }

    run L_所有文件名称规范化@{
        val sfis = req.listSubdirFiles().map { it.to_SimpleFileItemJava() }
        val n = f_normalize_name_所有文件名称规范化(
            sfis,
            auto_rename = true,
            handler = ::normalize_fname_规范化文件名称中的字符_2026
        )
        dr.infos_add("step72280 all filenames normalized. n:$n")
    }

    run L_文件名称进行必要的简繁转换@{
        var cnt = 0
        req.listSubdirFiles().forEach { f ->
            //暂时仅仅实现 繁体转变为简体
            val nname = f.name.to_simplified_chinese()// OpenCCExampleZqd.traditionalToSimplified(f.name)
            if (nname != f.name) {
                val r = f.renameTo(File(f.parentFile, nname))
                assert(r) { "err37341 简繁文件重命名失败 $f" }
                cnt += 1
            }
        }
        dr.infos_add("step20193 to simplified chinese $cnt")
    }

    run L_处理仅仅下载audio的情况@{
        /*
        如果只有audio下载 此时只有m4a文件 而没有mp4文件。

        如果没有mp4文件 存在1个m4a文件 则将这个文件转换成mp4文件
        ffmpeg -i input.m4a -c copy output.mp4

        在meta中打上audio标记
        */
        val m4afile = req.listSubdirFiles().filter { it.extension == ext_m4a }.firstOrNull()
        val mp4file = req.listSubdirMp4().firstOrNull()

        val mp4target by lazy {
            m4afile!!;
            File(m4afile.parentFile, m4afile.nameWithoutExtension + ".mp4")
        }

        when {

            req.tag_audio && m4afile == null -> {
                val msg = "step20704 m4a file not found"
                return Pair(false, msg)
            }

            req.tag_audio && m4afile != null -> {
                ATAssert(mp4file == null) { "err31287" }
                val cmd = """
            #将m4a 文件转换为mp4文件
            ffmpeg -i "$m4afile" -c copy "$mp4target"
            """.trimIndent()
                val prcs = run_process_b(cmd).alsoAssure("err98517 $m4afile") { it.code_ok }

                ATAssert(mp4target.exists() && mp4target.length() > 0) { "err19011" }
                ATAssert(req.listSubdirMp4().size == 1) { "err82629" }
                m4afile.deleteIgnoreError()
                appLogger.info("step63294 remove audio file $m4afile")
            }

        }
    }

    run L_检查mp4文件是否存在@{
        val mp4fileslist = req.listSubdirMp4()
        if (mp4fileslist.size != 1) {
            val msg = "step57399 mp4 file bad. size:${mp4fileslist.size}"
            return Pair(false, msg)
        }

//        目录下最多只有一个mp4文件
        val mp4file = req.listSubdirMp4()[0]
        if (mp4file.length() < VideoParaIfc.v下载期间校验ffmpeg的文件大小上限) {
            val check = FFMpegUtils.f_check_检查视频文件是否格式正常_simple_a(mp4file)
            if (check != null) {
                val msg = "step67753 mp4file data err ${TakaServerLogEvent.v2138_DownVideoFFmpegError}."
                AT2.recordCnt(TakaServerLogEvent.v2138_DownVideoFFmpegError).log_info()
                return@video_check Pair(false, msg)
            }
        }
    }


    if (false) run Ltmp处理特殊文件名称@{
        //        如果文件名称以 #开头
        //重命名文件 去掉#符号 将所有#符号开头的文件重新命名
        //似乎这个功能是不需要了 现在文件名称不会如此了！！
        fun fbad() = req.listSubdirFiles().filter { it.name.startsWith("#") }
        while (fbad().isNotEmpty()) {
            fbad().forEach { f ->
                f.renameTo(File(f.parentFile, f.name.drop(1)))
            }
        }
    }

    /*
    ==========================================================
    到此 已经生成的文件 其名称不能再次变动。
     */


    // 此时目录下最多只有一个mp4文件
    val mp4file: File = req.listSubdirMp4_first()
    val prm = parse_mp4_fname_yvid(mp4file.name)!!

    run {
        //将文件名的字节数量记录到日志
        val fnsize = mp4file.name.toByteArray(Charsets.UTF_8).size
        dr.infos_add("step52581 mp4 filename bytes: $fnsize")
    }



    run L_webp等文件检查@{

        listOf(".webp", ".description").forEach { ext ->
            val webpfile = File(mp4file.parentFile, prm.base_part() + ext)
            val msg = "step22222 $ext file err. parse:${prm}, file:$webpfile"
            when {
                webpfile.exists().not() && ext == ".webp" -> {
                    AT2.recordCnt(TakaServerLogEvent.v2137_DownVideoWebpError)
                    appLogger.info(msg.also_append_dlog())
                }

                webpfile.exists().not() && ext == ".description" -> {
                    AT2.recordCnt(TakaServerLogEvent.v2139_DownVideoFileError)
                    appLogger.info(msg.also_append_dlog())
//                    return@handle_and_check_ok Pair(false, msg)
                }

            }
        }

        run L生成缩略图_small_webp@{

            val webp = req.listSubdirFiles()
                .filter { it.name.endsWith(ext_webp) }
                .firstOrNull()
            if (webp == null) {
                val msg = "step51200 no webp file"
                return@video_check Pair(false, msg)
            }

            val smallfname = "_gen_small_[${req.yvid}].webp"
            val smallwebp = File(webp.parentFile, smallfname)
            val r = gen_small_webp(webp, target = smallwebp)
            if (r) {
                ATAssert(smallwebp.exists() && smallwebp.length() > 0) { "err17571" }
            } else {
                val msg = "step98164 bad small webp file"
                return@video_check Pair(false, msg)
            }
        }
    }

    val md5hex = CodecMD5.calculateMD5(mp4file.toPath())


    run L_生成MetaInfoJson@{
        //info.json 确保文件存在
        //    如果存在 读取格式 看是否正常
        val infofile = mp4file.to_video_ytbdownload_infojson_file()
        if (infofile.exists().not()) {
            val msg = "step43836 info json file err."
            return@video_check Pair(false, msg)
        }
        val yij: YtbInfoJsonJava = YtbInfoJsonJava.parse_from_ytb_infojson_file(infofile)

        if (yij.channel_id.isNullOrEmpty()) {
            val msg = "step96204 info json file err."
            return@video_check Pair(false, msg)
        }

        f_set_result_from_yij(dr, yij)

        run L生成metajson@{
            //生成 _simple_[xxxx].meta.json 文件
            val ytbinfojson: YtbInfoJsonJava = yij//YtbInfoJsonJava.parse_from_ytb_infojson_file(infofile)
            val ymj = YtbMetaJson(
                yvid = prm.yvid,
                name = ytbinfojson.title,
                md5sum = md5hex,
                mtime = mp4file.lastModified(),
                only_audio = req.tag_audio,
                ytb_info_json = ytbinfojson
            )
            val jsonStr = user_json_pretty.encodeToString(ymj)

            val meta_fname = YtbMetaJson.get_simple_metajson_fname(prm.yvid)
            File(req._video_local_cache_dir, meta_fname)
                .writeText(jsonStr)
            iprint_debug("write meta.json file")
        }


    }

    run L_md5file@{

        run L生成webp_md5file@{
            val webpFile = req.listSubdirFiles()
                .filter { it.name.endsWith(ext_webp) }
                .firstOrNull().NN("err61744")
            val md5hex = CodecMD5.calculateMD5(webpFile.toPath())
            val hexline = "$md5hex *${webpFile.name}"
            File(webpFile.parentFile, webpFile.name + ".md5")
                .writeText(hexline)
        }

        val hexline = "$md5hex *${mp4file.name}"
        //        生成同样文件名称的md5文件
        //        直接在原始文件名称后面添加后缀
        File(mp4file.parentFile, mp4file.name + ".md5")
            .writeText(hexline)


        /*
        生成2个md5文件。

        这个md5文件并没有用到？是什么作用？

        原来的方案是来自yt-dlp 但是这个方案总是很奇怪的。里面包括了title的部分，很不好处理。
        改成简单的格式。 yyyyy_[xxxxx].md5
        yyyyy是生成该文件的时候的epoch-secs部分。
        xxxxx 这是video的原始id部分。

        md5文件用#开头的行是可以用作注释的。虽然这不在规范中。
        在注释中包括开始 2k字节 的md5数值。
        double-commander 并不支持#注释的功能。所以后来去掉了这个数据。


         */
        val md5base32 = Md5Base32Example.f_md5_to_base32_lowercase(md5hex)
        val mf2name = "${AutoGenPrefix}${dr.start_epoch_ms}_" +
                "${YtbRepoBag.Md5Base32Str}-${md5base32.takeLast(5)}_[${req.yvid}].md5"
//        val hexheader = calculateMD5_SizeLimit(mp4file, size_lmt = Mp4HeaderSizeLmt)
//        val hexheaderline = "#$Mp4HeaderSizeLmt:$hexheader"
        File(mp4file.parentFile, mf2name)
            .writeText(
                listOf(
//                    hexheaderline,
                    hexline
                )
                    .joinToString("\n")
            )
    }


    run L_ffmpeg_probe文件生成@{
        val probejson = FFMpegUtils.ffprobe_info_json_str(mp4file)

        run {
            /*
            增加生成与mp4同名的ffpb-json文件
            tt-xxx[yyyy].mp4.ffpg.json

             */
            val ffpbJsonFname = "${mp4file.name}.ffpb.json"
            File(mp4file.parentFile, ffpbJsonFname).writeText(probejson)
        }

        run {
            /*
            生成这种格式 方便后续对视频的元数据的了解。
            20261006 这个fname中包括的ms 原来是 dr.start_epoch_ms 现在改成mp4file.mtime

            */
            val ffpbJsonFname = "${AutoGenPrefix}${mp4file.lastModified()}_[${req.yvid}].ffpb.json"
            File(mp4file.parentFile, ffpbJsonFname)
                .writeText(probejson)
        }
    }

    run L_对所有的json文件内容pretty@{
        // use jq command to prettify json files.
        fun f_pretty(sf: File) {
            ATAssert(sf.extension == "json")
            val tfname = "__tmp_${RandomUtil.randomChar(8)}.json"
            val tf = File(sf.parentFile, tfname)
            sf.renameTo(tf)
            ATAssert(sf.exists().not() && tf.exists()) { "err39744" }
            cmdRunnerDefault.run_process_b(cmd = """ jq . "${tf}" > "$sf"  """)
                .alsoAssure("err73253") { it.code_ok }
            ATAssert(sf.length() > 0) { "err38031" }
            tf.deleteIgnoreError()
        }

        req.listSubdirFiles().asSequence()
            .filter { it.extension == "json" }
            .forEach { f_pretty(it) }

        iprint_debug("all json file prettified.")
    }


    run L进行最后的文件名称检查@{

        val r = check_video_dir(req._video_local_cache_dir, yvid = req.yvid, dirok = true)
        when (r) {
            is StringResult.Ok -> {}
            is StringResult.Err -> {
                val msg = "err88603 check invalide ${req._video_local_cache_dir} ${r.message}"
                return@video_check Pair(false, msg)
            }
        }
        dr.infos_add("step81285 all filenames checked ok.")

    }


    appCtx.last_success_video_timestamp.set(AtSys_now_ms)
    return Pair(true, null)
}

sealed interface ResultSimple<out T> {

    val ok: Boolean get() = this is Ok

    data class Ok<T>(val value: T) : ResultSimple<T>
    data class Err(val message: String) : ResultSimple<Nothing>
}

