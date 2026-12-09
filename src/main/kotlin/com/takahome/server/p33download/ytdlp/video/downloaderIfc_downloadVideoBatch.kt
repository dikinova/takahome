@file:Suppress(
    "LocalVariableName", "RedundantLabel", "SpellCheckingInspection", "FunctionName",
    "SimplifyBooleanWithConstants", "RemoveSingleExpressionStringTemplate"
)
@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.ytdlp.video

import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.file.DkFileUtils
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.ccommon.withThousandSeparator
import com.dkn.jvm.dcommon.AT2.Companion.recordGetValue
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.server.ssh.L
import com.dkn.jvm.ytbtool.download.DownResult
import com.dkn.jvm.ytbtool.download.VideoParaIfc
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.jcommon.TakaServerLogEvent.v2130_DownVideoErr
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.user_data.zdkn.appSshParams
//import com.takahome.server.p33download.user_data.zqd.app_ssh_params_NN
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import java.time.Duration
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.seconds

/*
临时增加的一个变量。因为这个下载的接口是列表，不好增加字段了。
每次调用函数都会重置变量。
 */
var appState_download_video_total_bytes: Long = 0L


fun YtdlpDownloaderIfc.downloadVideoBatch(
    paras: List<VideoParaIfc>,
    v下载总字节额度: Long,
    v下载时间限制: Duration = Duration.ofHours(3),
    v下载错误限制: Int = 20,
    vOkRecordKey: String? = null,
    /*

    如果打开 将在完全下载之后 将数据最后删除。仅仅是作为自动测试的时候使用。
    */
    _autoCleanAfterDownloaded: Boolean = false,
    _check_specified_hour: Boolean = false,
    /* 注意这个参数，非常危险，非常容易造成数据损失。不要随意打开。 */
    _cleanCacheDirBefore: Boolean = false,
): List<DownResult> {


    assert(!_autoCleanAfterDownloaded) { "err74111 该参数已经不再使用" }
    assert(!_check_specified_hour) { "err37897" }
    val logger_a = L.ytb_video.A
    if (!appCtx.allow_video_download) {
        log2_info("step18310 video downloading disabled")
        return listOf()
    }

    run LCheckA@{
        ATAssert(v下载总字节额度 >= 0) { "err99604 bad 下载额度. $v下载总字节额度" }
        ATAssert(paras.distinctBy { it.uuid }.size == paras.size) {
            "err46511 bad reqs duplicate"
        }
    }

    if (_cleanCacheDirBefore && paras.isNotEmpty()) {
        val dir = (paras[0]._video_local_cache_dir)
        DkFileUtils.cleanDirectory(dir)
    }

    thread_sleep(1.seconds)

    val _startepoch = AT3.fepochSecs_double()
    val _download_all_sumsize = AtomicLong(0)
    var _err_cnt = 0
    val _logged_once = AtomicBoolean(false)

    //初始化check-time 防止这个时间值跨越多个loop调用。
//    app_jkj_start_hour_of_day2?.let { app_ctx.check_across_specified_hour(it) }
    f检查RemoteDirSize()

    val drs = paras.mapIndexed { _paraidx, para ->

        if (AT3.fepochSecs_double() - _startepoch > v下载时间限制.toSeconds()) {
            f_log_only_once(_logged_once, TakaServerLogEvent.v2147_DownVideoTimeLimit)
            return@mapIndexed null
        }
        assert(v2130_DownVideoErr.toString() == v2130_DownVideoErr.name)


        if (
            _err_cnt >= v下载错误限制
            || recordGetValue(v2130_DownVideoErr, LocalDate.now()) > appPara.max_daily_errors
        ) {
            f_log_only_once(_logged_once, TakaServerLogEvent.v2148_DownVideoErrsLimit)
            return@mapIndexed null
        }

        if (_download_all_sumsize.get() >= v下载总字节额度) {
            //无论是否下载成功，根据总额度 当前下载文件size-sum 计算剩余额度。如果剩余无额度，则break
            f_log_only_once(_logged_once, TakaServerLogEvent.v2149_DownVideoTotalLimit)
            return@mapIndexed null
        }

        ATAssert(!para.yvid.startsWith("https://")) { "err40832. yid:${para.yvid}" }

        //        ---------------------------------------------


        logger_a.log(
            ("step69674 start download. " +
                    "[${_paraidx + 1}/${paras.size}], " +
                    "url:${para.url}, " +
                    "host:${appSshParams?.host}, "
//                    "run-start:${downResult.run_start}, " +
//                    "run-id:${downResult.run_id}, " +
//                    "r-str:$fn_rstr, "
                    )//.also_append_dlog()
        )

        val vdownloader = YtdlpDownloaderIfc.default()
        val dresult = vdownloader.videoDownloadSingle(
            para = para,
            videoOkRecordKey = vOkRecordKey
        )

        when {
            dresult.ok -> {
                _err_cnt += 1
            }

            else -> {

            }
        }

        appLogger.info(
            ("step40966 end download video. " +
                    "[${_paraidx + 1}/${paras.size}], " +
//                    "ok:${downResult.ok}, " +
//                    "dirsize:${_files_size.WTS_}, " +
                    "sumsize:${_download_all_sumsize.toLong().WTS_}, " +
//                    "avgrate:${avgrate.toInt().WTS_}, " +
                    "lmtsize:${v下载总字节额度.WTS_}, " +
                    "url:${para.url}, "
//                    "rstr:$fn_rstr, " +
//                    "\n" +
//                    "$mheader"
                    )//.also_append_dlog()
        )
        return@mapIndexed dresult


    }.filterNotNull()

    // +0.1 是防止产生分母0
    val avgrate = _download_all_sumsize.get() / ((AT3.fepochSecs_double() + 0.1 - _startepoch))
    val okcnt = drs.count { it.ok }
    appLogger.info(
        ("step37118 download all videos end. " +
                "n:${paras.size}, " +
                "ok:$okcnt, " +
                "avgrate:${avgrate.toLong().withThousandSeparator()} bytes/s")
    )
    return drs
}



