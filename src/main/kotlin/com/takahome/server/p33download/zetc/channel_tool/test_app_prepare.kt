package com.takahome.server.p33download.zetc.channel_tool


import com.dkn.common.acommon.log_warn
import com.dkn.common.acommon.trimToNull
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.server.ssh.ProcessResultIfc
import com.dkn.jvm.ytbtool.download.ChannelVideoReqIfc
import com.dkn.jvm.ytbtool.download.PListParaIfc
import com.takahome.server.main.AppStarterParaIfc
import com.takahome.server.main.AppStarterSubcmd
import com.takahome.server.main.startTakaServer
import com.takahome.server.p30service.etc.app_work_tmp_dir
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.user_data.zdkn.appSshParams
//import com.takahome.server.p33download.user_data.zqd.app_ssh_params_NN
import com.takahome.server.p33download.user_data.zdkn.app_ssh_params_NN_
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.channel.channelListVideos
import com.takahome.server.p33download.ytdlp.list.plistListVideos
import com.takahome.server.p33download.ytdlp.video.ssh_simple_run
import com.takahome.server.p33download.ytdlp.video.videoDownloadSingleJson
import com.takahome.server.p33download.ytdlp.video.videoDownloadSingleSimpleA
import com.takahome.server.p33download.zetc.channel_tool.TestUtils.tcba
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

suspend fun app_prepare_for_test() {

    startTakaServer(object : AppStarterParaIfc {
        override fun subcmd(): String = AppStarterSubcmd.v20TestDownload.name
    })

    /*
    这是一个工具类。方便在gui中直接启动 用来查询channelid等等的。

     */

    AT3._app_profile = "dev"
    AT3._tmp_dir = app_work_tmp_dir()

    run {
        /*
        测试ssh 是否正常配置
        server是否可以正常链接

            登录ssh 执行 date 返回基本信息

            登录ssh 执行yt-dlp --version 返回基本信息


            执行curl --version

            执行curl --version --proxy 返回基本信息


            登录ssh 执行yt-dlp --proxy test-url 返回基本信息




        proxy是否正常配置



         */
        val proxyOpt = appCtx.proxyOptStr()

        val tcs: List<ITestChecker> = listOf(
            tcba("date"),
            tcba("curl --version"),

            /*
            https_proxy=http://192.168.8.80:7894 curl https://www.youtube.com

             */
            tcba("curl https://www.youtube2222.com", fexitCode = { it != 0 }),
            tcba("$proxyOpt curl https://www.youtube22222.com", fexitCode = { it != 0 }),
            tcba("$proxyOpt curl https://www.youtube.com"),

            tcba("${appPara.sys_para_export_path_env_default}; yt-dlp --version"),


        )

        try {

            println("step28375 testpre begin")

            testRunTestCheckers(tcs)


//            check(false) { "err39420" }


        } finally {

//            app_ctx.stop_all_schedulers()

            println("step28375 testpre end")

        }


    }


}

suspend fun testRunTestCheckers(
    tcs: List<ITestChecker>,
    period: Duration = 1.seconds
) {
    tcs.forEach { tc ->
        when {
            tc.cmd != null -> {
                val ssr = when {
                    appSshParams != null -> {
                        val ssr = ssh_simple_run(cmd = tc.cmd!!, params = app_ssh_params_NN_)
                        ssr
                    }

                    else -> {
                        appCtx.cmdRunner.run_process_b(cmd = tc.cmd!!, verbose = false)
                    }
                }
                val err = tc.cmdCheck(ssr)
                check(err == null) { "err71813 $err" }
                thread_sleep(period)
            }

            else -> {
                val err = tc.run()
                check(err == null) { "err85071 $err" }
                thread_sleep(period)
            }
        }

    }
}

interface ITestChecker {
    val cmd: String? get() = null
    fun cmdCheck(pr: ProcessResultIfc): String? = null

    fun run(): String? = AT3.unimplemented()

    companion object {


    }
}


object TestUtils {

    fun tcba(
        cmd: String,
        fexitCode: ((Int) -> Boolean) = { it == 0 }
    ): ITestChecker {
        return object : ITestChecker {
            override val cmd: String = cmd

            override fun cmdCheck(pr: ProcessResultIfc): String? {
                when {
                    (pr.success || true) && (fexitCode(pr.exitCode)) -> {
                        return null
                    }

                    else -> {
                        log_warn(pr.printSimpleA())

                        return "err66518 ${cmd.take(100)}"
                    }
                }
            }
        }
    }

    fun download_yvid_json(yvid: String): ITestChecker {
        return object : ITestChecker {
            override fun run(): String? {
                val dr = YtdlpDownloaderIfc.default().videoDownloadSingleJson(
                    yvid = yvid
                )

                when {
                    dr.ok && dr.ytb_info_json != null -> return null
                    else -> return dr.err.trimToNull() ?: "err21266"
                }

            }
        }
    }

    fun download_video_simple_a(yvid: String): ITestChecker {
        return object : ITestChecker {
            override fun run(): String? {
                val dr = YtdlpDownloaderIfc.default().videoDownloadSingleSimpleA(
                    yvid = yvid
                )

                when {
                    dr.ok && dr.ytb_info_json != null && dr.ytb_info_json!!.duration > 0 -> return null
                    else -> return dr.err.trimToNull() ?: "err96660"
                }

            }
        }
    }


    fun download_channel(chanId: String): ITestChecker {
        return object : ITestChecker {
            override fun run(): String? {
                val res = YtdlpDownloaderIfc.default().channelListVideos(
                    object : ChannelVideoReqIfc {
                        override val channel_id: String
                            get() = chanId
                    })

                when {
                    res.isSuccess && res.getOrThrow().isNotEmpty() -> return null
                    else -> return "err87015"
                }

            }


        }
    }

    fun download_plist(plistId: String): ITestChecker {
        return object : ITestChecker {
            override fun run(): String? {
                val res = YtdlpDownloaderIfc.default().plistListVideos(
                    PListParaIfc.simpleA(plistId = plistId)
                )

                when {
                    res.isSuccess && res.getOrThrow().isNotEmpty() -> return null
                    else -> return "err38903"
                }

            }


        }
    }


    /*



     */
}




