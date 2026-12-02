package com.takahome.server.p33download.ytdlp

import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.server.ssh.L
import com.dkn.jvm.server.ssh.ssh_cmd_清理过期文件
import com.dkn.jvm.ytbtool.download.DownResult
import com.dkn.jvm.ytbtool.download.VideoParaIfc
import com.takahome.server.p33download.user_data.zqd.app_ssh_params
//import com.takahome.server.p33download.user_data.zqd.app_ssh_params_NN
import com.takahome.server.p33download.ytdlp.video.VNameHandlerIfc
import com.takahome.server.p33download.ytdlp.video.f_download_video_single
import com.takahome.server.p33download.ytdlp.video.ssh_simple_run
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlin.time.Duration.Companion.seconds

interface IYtdlpDownloader {


    val videoHandlerB: VNameHandlerIfc get() = VNameHandlerIfc._defaultB


    val _dev_pause_3s_wait_network_after_download_cmd get() = 3.seconds// 1000L * 5//60 * 3


    val logger_a get() = L.ytb.A
    val logger_b get() = L.ytb.B
    val logger_c get() = L.ytb.C

    fun videoDownloadSingle(
        para: VideoParaIfc,
        videoOkRecordKey: String? = null,
    ): DownResult {

        return f_download_video_single(
            para = para,
            videoHandlerB = videoHandlerB,
            vOkRecordKey = videoOkRecordKey
        )

    }


    fun f_清空remote_data_yid_dir(para: VideoParaIfc) {
        val sshParams = app_ssh_params
        if (sshParams == null) {
            return
        }

        runBlocking {
            AT3.corIoScope.async {
                ssh_simple_run(
                    """
                    rm "${para._remote_dir}"/* -rf
                    ${ssh_cmd_清理过期文件(para._remote_dir.toFile())}
                    ${ssh_cmd_清理过期文件(sshParams.remoteScriptDir.toFile())}
                    
                """.trimIndent(),
                    params = sshParams
                )
            }.await()

        }
    }


    companion object {

        fun default(): IYtdlpDownloader {
            return object : IYtdlpDownloader {}
        }

    }

}