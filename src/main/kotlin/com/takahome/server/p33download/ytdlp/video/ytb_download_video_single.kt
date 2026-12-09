@file:Suppress("KotlinConstantConditions", "LocalVariableName", "ObjectPropertyName")

package com.takahome.server.p33download.ytdlp.video

//import com.takahome.server.p33download.user_data.zqd.app_ssh_params_NN
import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONWriter
import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.log_debug
import com.dkn.common.acommon.splitLinesSimple2025aTextPreprocessor
import com.dkn.common.acommon.trimToNull
import com.dkn.common.acommon.wrapDoubleQuotes
import com.dkn.common.acommon.ytb.YtbConf
import com.dkn.jvm.bcommon.*
import com.dkn.jvm.bcommon.file.DkFileUtils
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.file.delete_directory_quietyly
import com.dkn.jvm.bcommon.file.f_my_cleandir
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.ccommon.padZeroStr
import com.dkn.jvm.dcommon.*
import com.dkn.jvm.server.ssh.ProcessResultIfc
import com.dkn.jvm.server.ssh.SSHCommandParamsIfc
import com.dkn.jvm.server.ssh.SSHCommandParamsIfc.Companion.remoteSubDirLastPart
import com.dkn.jvm.server.ssh.SSHExecutor
import com.dkn.jvm.server.ssh.bashScriptSshKillProcess
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.download.*
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.dkn.jvm.ytbtool.to_normalized_filename_v2026
import com.github.houbb.heaven.util.util.RandomUtil
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p33download.DLItemType
import com.takahome.server.p33download.DownloadItem
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.jobs.inMillis
import com.takahome.server.p33download.msg.f_msg_check_other
import com.takahome.server.p33download.msg.f_msg_start_writefile
import com.takahome.server.p33download.service.YtdlpService
import com.takahome.server.p33download.starter.app_timer_scheduler_veryslow
import com.takahome.server.p33download.user_data.f_app_cal_download_video_ratelimit_now_此时下载速度限制
import com.takahome.server.p33download.user_data.zqd.app_ssh_params
import com.takahome.server.p33download.user_data.zqd.app_ssh_params_NN_
import com.takahome.server.p33download.ytdlp.IYtdlpDownloader
import org.apache.commons.io.FileUtils
import java.io.File
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds


private val _app_logger get() = appLogger


fun IYtdlpDownloader.f_download_video_single(
    para: VideoParaIfc,
    videoHandlerB: VNameHandlerIfc?,
    vOkRecordKey: String? = null,
): DownResult {

    val start_secs = AT3.fepochSecs_double()
    val start_epoch_ms = (start_secs * 1000).toLong()
    val randPathWithYid = "$start_epoch_ms-${random_number_str(6)}/${para.yvid}"// random_number_str(6)

    run {
        /*
            已经眼看要下载 更新一些基本参数
        //这个网络限速 是根据运行时间来计算的 不是提前设置的。
             */
        para._rate_limit = f_app_cal_download_video_ratelimit_now_此时下载速度限制()

        para._remote_dir = when {
            app_ssh_params != null -> {
                (app_ssh_params_NN_.remoteDataDir + "/$randPathWithYid")
            }

            else -> {
                $$"$HOME/$$remoteSubDirLastPart/$$randPathWithYid"
            }
        }

        para._video_local_cache_dir = File(appDirLayout.work_cache_dir, "/$randPathWithYid")
            .makedirsIfNotExist()

    }

    val cmd_ytb_lines: String = with(para) {
        //
        val cmd_ytb_lines_: String = with(para) {
            """
        $base_cmd_ \
            $video_cmd_ \
            ${url.wrapDoubleQuotes()}
    
        """.trimIndent().trim()._cmdTrimLines()
        }

        val r = """
        $bashScriptSshKillProcess
        
        mkdir -p ${para._remote_dir}
        
        $cmd_ytb_lines_
    
        """.trimIndent().trim()._cmdTrimLines()

        r
    }

    val downResult = DownResult(
        uuid = para.yvid,
        cmd = cmd_ytb_lines,
        req = para,
        url = para.url,
        run_id = RandomUtil.randomChar(12),
        run_start = (start_secs * 1000).toLong(),
    )
    downResult.start_epoch = start_secs
    downResult.start_epoch_ms = (downResult.start_epoch * 1000).toLong()
    val dr = downResult

    /*
        为每一次下载 都生成特定的dlog文件 进行单独的保存 方便后续查看日志
         */
    val _yidstr = para.yvid.to_normalized_filename_v2026()
    val dlog_file = File(
        appDirLayout.app_index_etc_dlog_dir,
        "_dlog_${dr.run_start}_runid-${dr.run_id}_[${_yidstr}].dlog.txt"
    )
    val _consumer_msg = f_dlog_file(dlog_file)
    downResult.print_debug = { s: String ->
        //这种方式来对iprint-debug函数进行增强处理。
        //此处 iprint-debug 这是访问全局变量
        log_debug(s)
        _consumer_msg.accept(s)
    }
    //这是局部变量
    fun _iprint_debug(s: String) = downResult.print_debug!!(s)
    fun String.alsoAppendDlog(): String {
        _iprint_debug(this)
        return this
    }

    para.infos.forEach { _iprint_debug(it) }

    val fn_rcode = videoHandlerB?.next_r ?: 0
    val fn_rnd = Random.nextInt(app_RRndMax / 10, app_RRndMax)
    val fn_rstr = "${fn_rcode.toInt().padZeroStr(app_RIdDigits)}${fn_rnd}"

    logger_a.log(
        ("step43848 start download. " +
                "url:${para.url}, " +
                "host:${app_ssh_params?.host}, " +
                "run-start:${downResult.run_start}, " +
                "run-id:${downResult.run_id}, " +
                "r-str:$fn_rstr, ").alsoAppendDlog()
    )

    _iprint_debug("step2260 cmd: \n${cmd_ytb_lines}")

    val idOriginal = para.yvid

    if (!para.skip_download_video) {
        if (para._video_local_cache_dir.exists()) {
            f_my_cleandir(para._video_local_cache_dir)
        }
        write_request_json_file(para, cmd_ytb_lines, downResult)
        AT2.recordCnt(TakaServerLogEvent.v2130_DownVideoBegin, msg = AT3.dt_str_simple_a)

        appCtx.videoPutDLItem(DownloadItem(yid = para.yvid, ditype = DLItemType.begin, ms = AtSys_now_ms))
    }


    if (!para.ignore_msg_dir) {
        val other_msg = f_msg_check_other(para.yvid.toYtbIdJava())
        if (other_msg != null) {
            iprint_info("step75585 $other_msg".alsoAppendDlog())
            AT2.recordCnt(TakaServerLogEvent.v2170_VideoOtherDownloaded)
            downResult.rstatus = DownResultStatusType.Err92OtherDownloaded
            return downResult
        }

        /*
            在msg-dir中写入开始下载的信息。目的是为今后的扩展和多节点协调提供支持。
             */
        f_msg_start_writefile(para)
    }


    val _proc_run_state = AtomicBoolean(true)
    //使用弱引用，是确保 runstate回收之后，线程能自动停止。
    val _weakRef: WeakReference<AtomicBoolean> = WeakReference(_proc_run_state)
    thread_周期统计检查打印目录大小(
        para, downResult,
        running_wref = _weakRef,
        call_back = { para -> print_ssh_remotedir_size(para._remote_dir) })

    val cache_dir_size_a = linux_local_cal_dirsize(para._video_local_cache_dir)

    run L判断是否需要提前清空video_cache_dir@{
        /*
            为了防止问题 最好还是清空目录
             */
        if (para._video_local_cache_dir.exists()) {
            DkFileUtils.cleanDirectory(para._video_local_cache_dir)
        }
        _iprint_debug(f_files_info(para._video_local_cache_dir))
    }

    //------------------------- 开始实际执行ytdlp下载-------------------------
    val procs: ProcessResultIfc = run {
        val VER_v1 = "v1"
        val VER_v2 = "v2"

        val VER = VER_v2
        when (VER) {
            VER_v2 -> {
                YtdlpService.curr.ytdlpRunWithRedisLock(
                    rdsClient = appCtx,
//                    hostKey = appCtx.redisHostKey,
                    info = ""
                ) {
                    /*
                       通过ssh执行之后 还同时将数据拷贝到本地目录。
                       */
                    val sshParams = app_ssh_params
                    when {
                        sshParams != null -> {
                            ssh_simple_run(bashScriptSshKillProcess, params = sshParams)

                            SSHExecutor.execute(
                                object : SSHCommandParamsIfc by sshParams {
                                    override val command: String = cmd_ytb_lines
                                    override val remoteDataDir: String = para._remote_dir
                                    override val downloadFiles: Boolean = true
                                    override val localClientDir: String = para._video_local_cache_dir.toString()
                                })
                                .toProcessResult()
                        }

                        else -> {
                            val pr = appCtx.cmdRunner.run_process_b(cmd = cmd_ytb_lines, verbose = false)

                            val cmd = """
                                    mkdir -p ${para._video_local_cache_dir}
                                    cp -r ${para._remote_dir}/* ${para._video_local_cache_dir}
                                """.trimIndent().trim()
                            appCtx.cmdRunner.run_process_b(cmd = cmd, verbose = false)

                            pr

                        }
                    }


                }
            }

            VER_v1 -> {
                AT3.deprecated()
            }

            else -> {
                AT3.never()
            }
        }
    }
    //-------------------------- 执行ytdlp完毕 --------------------------
    _proc_run_state.set(false)
    val end_secs = AT3.fepochSecs_double()
    val stderrHasErrorLine: String? = procs.stderr.lines()
        .firstOrNull { it.startsWith("ERROR:") }
    val (pr_rc, pr_out, pr_err) = run {
        val LenLmt = 3000
        Triple(
            procs.exitCode,
            lmtOutputStrip(procs.stdout, LenLmt),
            lmtOutputStrip(procs.stderr, LenLmt)
        )
    }

    run LParseYtdlpVersion@{
        /*
            YTD-RUN-VERSION 2026.08.19
             */
        val currVersion = pr_out.lineSequence()
            .firstNotNullOfOrNull {
                when {
                    it.startsWith(para.cmdYtdRunVersionKeyword) ->
                        it.drop(para.cmdYtdRunVersionKeyword.length).trim()

                    else -> null
                }
            }
            ?: return@LParseYtdlpVersion
        appCtx.state.ytdlp_run_version = currVersion
    }

    run {
        /*
            此时正常情况下 已经有文件拷贝到本地 打印文件
             */
        _iprint_debug(f_files_info(para._video_local_cache_dir))
    }

    run {
        val video_cachedir_size = linux_local_cal_dirsize(para._video_local_cache_dir)
        appState_download_video_total_bytes += video_cachedir_size

        val cache_dir_size_b = linux_local_cal_dirsize(para._video_local_cache_dir)

        log2_info("step28588 end download. rc:$pr_rc url:${para.url} ".alsoAppendDlog())
        log2_info("step14154 cache-size-a:${cache_dir_size_a.WTS_} cache-size-b:${cache_dir_size_b.WTS_} cache-dir:${para._video_local_cache_dir}".alsoAppendDlog())
        val msg = "step25266 rc:$pr_rc err:${pr_err}".alsoAppendDlog()
        (if (pr_rc != 0) appLogger.atInfo() else appLogger.atDebug()).log(msg)

        f_清空remote_data_yid_dir(para)

    }

    if (para.skip_download_video && para.dump_json) {
        when {
            stderrHasErrorLine != null -> {
                _iprint_debug("step60465 dump json. has errors. ${stderrHasErrorLine.take(1000)}")
                downResult.ok = false
                downResult.rstatus = DownResultStatusType.Err99Etc
                return downResult
            }

            else -> {
                val jstr = f_trim_NoNeedHeadLines(procs)
                val yij = YtbInfoJsonJava.parse_from_ytb_infojson(jstr)
                if (yij != null) {
                    f_set_result_from_yij(downResult, yij)
                }

                _iprint_debug("step67384 dump json. dur:${downResult.ytb_duration}")
                downResult.ok = downResult.ytb_duration > 0
                downResult.rstatus = if (downResult.ok) DownResultStatusType.Ok else DownResultStatusType.Err99Etc
                return downResult
            }
        }
    }

    Thread.sleep(_dev_pause_3s_wait_network_after_download_cmd.inMillis)

    downResult.apply {
        rcode = pr_rc
        stdout = pr_out
        stderr = pr_err
        this.start_epoch = start_secs
        this.start_epoch_str = epoch_mills_to_str((start_secs * 1000).toLong())
        this.end_epoch = end_secs
        this.end_epoch_str = epoch_mills_to_str((end_secs * 1000).toLong())
    }

    /*
        调用处理函数进行复杂处理
         */
    val (handle_ok, handle_msg) = ytbDownloadVideoHandleAndCheckOk(para, downResult)

    if (!handle_ok) {
        log2_info(handle_msg!!.alsoAppendDlog())
        downResult.infos_add(handle_msg!!)
    }
    val log2 = if (handle_ok) _app_logger.atDebug() else _app_logger.atInfo()

    val _files_size = para.listSubdirFiles().sumOf { it.length() }
    val _avgrate = _files_size / ((end_secs + 0.1 - start_secs))

    downResult.files_size = _files_size

    run {
        val pre = "=".repeat(25)
        val msg = "step57309 download video info. \n" +
                "$pre url:\n${para.url} \n" +
                "$pre cmd:\n${cmd_ytb_lines} \n" +
                "$pre rcode:\n${procs.exitCode} \n" +
                "$pre out:\n${pr_out} \n" +
                "$pre err:\n${pr_err} \n" +
                "$pre end"
        log2.log(msg.alsoAppendDlog())
    }

    when {
        handle_ok -> {
            downResult.apply {
                ok = true
                rstatus = DownResultStatusType.Ok
            }
        }

        !handle_ok -> {
            val drs: DownResultStatusType = setDownResultStatusType(pr_err, downResult)
            downResult.apply {
                ok = false
                rstatus = drs
            }
        }

        else -> AT3.never()
    }

    fun postLogMsg(): String {
        val mheader = "<".repeat(6) + "=".repeat(33)
        val avgrate = _files_size / ((end_secs + 0.1 - start_secs))
        val msg = ("end download video. " +
                "ok:${downResult.ok}, " +
                "rstatus:${downResult.rstatus}, " +
                "dirsize:${_files_size.WTS_}, " +
                "avgrate:${avgrate.toInt().WTS_}, " +
                "url:${para.url}, " +
                "rstr:$fn_rstr, " +
                "\n" +
                mheader)
        return msg
    }

    val _postLogMsg = postLogMsg()

    run L进行最后的文件生成和处理@{
        /*
            自动生成的文件 都必须 _开头 下划线开头。
//           保存 result文件

             */

        downResult.infos_add("download avgrate: ${_avgrate.toInt().WTS_}")

        val json = JSON.toJSONString(downResult, JSONWriter.Feature.PrettyFormat)
        val millis = (downResult.start_epoch * 1000).toLong()
//            此处必须使用 id-original 是为了跟yt-dlp本身的下载路径的配置保持一致。
        val tf = File(para._video_local_cache_dir, "_result_${millis}_[${idOriginal}].json")
        tf.parentFile.mkdirs()
        tf.writeText("${json}")
        _iprint_debug("write result.json file")

        //保存ytdlp命令
        val cmdf = File(para._video_local_cache_dir, "_cmd_${millis}_[${idOriginal}].txt")
        cmdf.writeText(cmd_ytb_lines)

        _iprint_debug("step72195 yvid:${para.yvid}")

        _iprint_debug("step15647 $_postLogMsg")

        //---------------------------------------------------------------
        //至此 dlog文件将拷贝。此后再写入该文件就无意义了。
        //---------------------------------------------------------------
        val dvaf = File(para._video_local_cache_dir, dlog_file.name)
        FileUtils.copyFile(dlog_file, dvaf)

        //当下载失败的时候 最好清除其他的文件。因为可能呈现各种状态。难以控制。
        val v清除下载文件当失败的时候 = true
        if (v清除下载文件当失败的时候 && !downResult.ok) {
            para.listSubdirFiles()
                .filter { !it.name.startsWith("_") }
                .forEach { it.deleteIgnoreError() }
        }


    }

    if (videoHandlerB != null && !para.skip_download_video) {
        val ctday = epoch_mills_to_str().take("2025-09-04".length)

        fun String.replaceUnderScore() = this.replace("_", "-")

        val ddirname: String = run {
            val CT = "ct"
            val meInst = appCtx.envInstance
            val no_pa = (downResult.rstatus ?: DownResultStatusType.Err99Etc).name
            val no_pb = downResult.error_hint?.let { "-$it" } ?: ""
            val okstr = if (downResult.ok) "yes" else "no-${no_pa}${no_pb}"
            val prefix = YtbConf.IdPrefix_vcode_ytbid
            val idpart = YtbIdJava(para.yvid).to_encoded_with_prefix(prefix)
            val cn_str = downResult.ytb_channel_name
                ?.replaceUnderScore()
                ?.trimToNull()
                ?.to_simplified_chinese() ?: "na"
            val ddirname = "$CT-${ctday}_r-${fn_rstr}_ok-${okstr}_i-${meInst}_cn-${cn_str}_${idpart}"
            ddirname
        }

        val cacheDir = para._video_local_cache_dir
        val VER = 1
        when {
            /*
                原来是用的nameto 后来发现最好 首先拷贝再删除。
                有时候会删除失败的，比如用户正在查看文件，可能会导致错误。
                 */
            VER == 0 -> AT3.never()

            VER == 1 -> {
                /*
                    基本的处理步骤是这样

                    首先复制到 da= destdir/ddirname
                    然后 delete vcdir

                    20250923 首先将目录写入 _ct-- 名称目录。完成之后 再 rename      如此可以让目录数据更有兼容性。数据拥有更强一致性。
                    首先将目录写入到 __tmp/xxx 目录下。表示是临时的中间目录。

                     */
                val dest_dir = para.dest_dir
                check(dest_dir.exists() && dest_dir.isDirectory) { "err85818" }

                val ddir = File(
                    dest_dir,
                    "${ctday.take("2025-09".length)}/$ddirname"
                )
                ddir.parentFile.mkdirs()
                check(!(ddir.exists())) { "err85725 $ddir" }

                val ddir_tmp: File = run {
                    //在名字前方附加前缀_ 进行区分
                    // 使用 __tmp 名称 前面并双下划线前缀 表示特殊目录 不是正常数据目录
                    val d = File(dest_dir, "__tmp/$ddirname")
                    d.mkdirs()
                    ATAssert(d.exists()) { "err87664 $d".alsoAppendDlog() }
                    d
                }

                val (_, msg) = dk_ignore_exception {
                    /*
                        这是什么原因导致的错误？ 还没有定位和确定原因。这个错误似乎已经消失。可能跟以前的临时文件mtime错误的bug有关。
                         */

                    val copyok = dk_retry_catch_exception(n = 5, log_msg = "step88807 copy dir") {
                        FileUtils.cleanDirectory(ddir_tmp)
                        DkFileUtils.copyDirectory(cacheDir, ddir_tmp)
                        sleep_milliseconds(1000 * 1)
                    }
                    ATAssert(copyok) { "err93926 copy dir failure. $cacheDir".alsoAppendDlog() }

                    FileUtils.moveDirectory(ddir_tmp, ddir)

                    Thread.sleep(RandomUtil.random(200, 2000).toLong())

                    appCtx.repo_service_base.refresh_save_sync()
//                        app_ctx.repo_service_old.refresh_save_sync()

                    //将ddir的内容复制到另外目录中。
                    copyDdirToVideoRecent(ddir = ddir)

                }

                if (msg != null) {
                    /*
                        真的会发生拷贝失败的情况? 后来似乎不再发生了。bug已经消失。
                        此时的一个办法是进行md5校验。最后会发现校验失败的。
                        所以，一个办法是，首先拷贝到特定目录，最后通过重命名的方式来决定ok-yes or ok-no

                         */
                    AT2.log_warn("warn92386 copy data error. msg:$msg".alsoAppendDlog())
                    AT2.recordCnt(TakaServerLogEvent.v2135_DownVideoCopyError)
                }

                if (downResult.ok) {
                    if (false) {
                        app_timer_scheduler_veryslow.submit {
                            //通知生成 r480 mp4 file
                            thread_sleep(3.seconds)
                            fgen_small_mp4(ddir)
                        }
                    }

                }

                val mp4name = para.listSubdirMp4().firstOrNull()?.name ?: ""

                log2_info(
                    ("step11656 data copy to dir:\n" +
                            "dir: $ddirname \n" +
                            "video-file:$mp4name").alsoAppendDlog()
                )

                delete_directory_quietyly(cacheDir)

            }

            else -> AT3.never()
        }

    }

    run L_Log_RecordCnts@{
        if (!para.skip_download_video) {
            if (downResult.ok) {

                AT2.recordCnt(TakaServerLogEvent.v2130_DownVideoOk)

                AT2.recordCnt(
                    TakaServerLogEvent.v2130_DownVideoOkBytes,
                    inc = _files_size.toInt(),
                )

                AT2.record_reset(
                    TakaServerLogEvent.v2133_LastDownVideoOk,
                    v = _files_size.toInt(),
                    t = true,
                    msg = "avgrate:${_avgrate.toInt().WTS_} yvid:${para.yvid}"
                )

                appCtx.videoPutDLItem(DownloadItem(yid = para.yvid, ditype = DLItemType.ok, ms = AtSys_now_ms))


                if (vOkRecordKey != null) {
                    AT2.recordCnt(vOkRecordKey)
                }
            } else {
                AT2.recordCnt(TakaServerLogEvent.v2130_DownVideoErr)
                AT2.recordCnt(TakaServerLogEvent.v2130_DownVideoErrBytes, inc = _files_size.toInt())

                val note = "${dr.rstatus}"
                appCtx.videoPutDLItem(
                    DownloadItem(
                        yid = para.yvid,
                        ditype = DLItemType.err,
                        ms = AtSys_now_ms,
                        note = note
                    )
                )

            }
        }
    }

    appLogger.info(
        "step81559 download video end. $_postLogMsg"
    )

    return downResult
}


fun copyDdirToVideoRecent(ddir: File) {

    val fromDir = ddir
    val vrd = appDirLayout.app_index_etc_RecentVideos_dir
    val toDir = vrd.resolve(ddir.name)

    runCatching {
        val N = appPara.sys_recent_video_keep_number
        FileUtils.copyDirectory(fromDir, toDir)
        vrd.listFilesAsList()
            .filter { it.isDirectory }
            .sortedBy { it.name }
            .reversed()
            .drop(N)
            .forEach {
                FileUtils.deleteDirectory(it)
            }

        val NF = 100*3
        val aFile = ddir.listFilesAsList()
            .filter { it.name.startsWith("_dlog_") }
            .first()
        val bFile = appDirLayout.app_index_etc_dlog_dir.resolve(aFile.name)
//        FileUtils.copyFile(aFile, bFile)
        appDirLayout.app_index_etc_dlog_dir.listFilesAsList()
            .sortedBy { it.name }
            .reversed()
            .drop(NF)
            .forEach { it.deleteIgnoreError() }

    }.onFailure { t ->
        appLogger.error(null, t)
    }

}


fun f_trim_NoNeedHeadLines(procs: ProcessResultIfc): String {
    // stdout中 前面有一些多余的打印行需要删除。剩余部分才是 ytdlp打印的json字符串。
    return procs.stdout.lineSequence()
        .dropWhile { it != cmdYtdlpBeginKeyword }
        .drop(1)
        .joinToString("\n")
}


private fun String._cmdTrimLines() = this.splitLinesSimple2025aTextPreprocessor()
    .joinToString("\n")


private fun f_files_info(para: File): String {
    if (para.exists().not()) return "step81251 dir not exists. $para"
    val ss = para.walkTopDown()
        .filter { it.isFile }
        .map { "file:$it \nsize:${it.length().WTS_}" }
        .joinToString("\n")
    val msg = "step81251 files in cache-dir \n$ss"
    return msg
}

