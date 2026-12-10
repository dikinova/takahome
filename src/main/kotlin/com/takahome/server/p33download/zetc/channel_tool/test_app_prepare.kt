package com.takahome.server.p33download.zetc.channel_tool


//import com.takahome.server.p33download.user_data.zqd.app_ssh_params_NN
import com.dkn.common.acommon.NN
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
import com.takahome.server.p33download.config.AppConfigJson
import com.takahome.server.p33download.user_data.zdkn.appSshParams
import com.takahome.server.p33download.user_data.zdkn.app_ssh_params_NN_
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.channel.channelListVideos
import com.takahome.server.p33download.ytdlp.list.plistListVideos
import com.takahome.server.p33download.ytdlp.video.ssh_simple_run
import com.takahome.server.p33download.ytdlp.video.videoDownloadSingleJson
import com.takahome.server.p33download.ytdlp.video.videoDownloadSingleSimpleA
import com.takahome.server.p33download.zetc.channel_tool.TestUtils.simpleCmdA
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

suspend fun appPrepareForTest() {

    val testPwd = "HelloHarry123"
    System.setProperty(AppConfigJson.ENVKEY_password, testPwd)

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

        val tcs: List<TestCheckerIfc> = listOf(
            simpleCmdA("date"),
            simpleCmdA("curl --version"),

            /*
            https_proxy=http://192.168.8.80:7894 curl https://www.youtube.com

             */
            simpleCmdA("curl https://www.youtube2222.com", cb = { it != 0 }),
            simpleCmdA("$proxyOpt curl https://www.youtube22222.com", cb = { it != 0 }),
            simpleCmdA("$proxyOpt curl https://www.youtube.com"),

            simpleCmdA("${appPara.sys_para_export_path_env_default}; yt-dlp --version"),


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

    thread_sleep(3.seconds)

}

suspend fun testRunTestCheckers(
    tcs: List<TestCheckerIfc>,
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

interface TestCheckerIfc {
    val cmd: String? get() = null
    fun cmdCheck(pr: ProcessResultIfc): String? = null

    fun run(): String? = AT3.unimplemented()

    companion object {


    }
}


object TestUtils {

    fun simpleCmdA(
        cmd: String,
        cb: ((Int) -> Boolean) = { it == 0 }
    ): TestCheckerIfc {
        return object : TestCheckerIfc {
            override val cmd: String = cmd

            override fun cmdCheck(pr: ProcessResultIfc): String? {
                when {
                    (pr.success || true) && (cb(pr.exitCode)) -> {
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

    val downloader get() = YtdlpDownloaderIfc.default()


    fun downloadYvidJson(yvid: String): TestCheckerIfc {
        return object : TestCheckerIfc {
            override fun run(): String? {
                val dr = downloader.videoDownloadSingleJson(
                    yvid = yvid
                )

                when {
                    dr.ok -> {
                        check(dr.ytb_info_json != null) { "err81206" }
                        return null
                    }

                    else -> {
                        return dr.err.trimToNull() ?: "err21266"
                    }
                }

            }
        }
    }

    fun downloadVideoSimpleA(yvid: String): TestCheckerIfc {
        return object : TestCheckerIfc {
            override fun run(): String? {
                val dr = downloader.videoDownloadSingleSimpleA(
                    yvid = yvid
                )

                return when {
                    dr.ok -> {
                        check(dr.ytb_info_json.NN("err32093").duration > 0)
                        null
                    }

                    else -> {
                        dr.err.trimToNull() ?: "err96660"
                    }
                }

            }
        }
    }


    fun downloadChannel(chanId: String): TestCheckerIfc {
        return object : TestCheckerIfc {
            override fun run(): String? {
                val res = downloader.channelListVideos(
                    object : ChannelVideoReqIfc {
                        override val channelId: String
                            get() = chanId
                    })

                return when {
                    res.isSuccess && res.getOrThrow().isNotEmpty() -> null
                    else -> "err87015"
                }

            }


        }
    }


    fun downloadChannelVideoJsonData(atId: String): TestCheckerIfc {
        return object : TestCheckerIfc {
            override fun run(): String? {
                val res = downloader.downloadChannelVideoJsonData(
                    channelAtId = atId
                )

                return when {
                    res != null -> {
                        check(res.ok && res.ytb_info_json.NN("err75529").channel_id != null) { "err72577" }
                        null
                    }

                    else -> {
                        "err12265"
                    }
                }

            }
        }
    }

    fun downloadPlist(plistId: String): TestCheckerIfc {
        return object : TestCheckerIfc {
            override fun run(): String? {
                val res = downloader.plistListVideos(
                    PListParaIfc.simpleA(plistId = plistId)
                )

                return when {
                    res.isSuccess && res.getOrThrow().isNotEmpty() -> null
                    else -> "err38903"
                }

            }


        }
    }


    /*

也可以逐條輸出 JSON：

yt-dlp --flat-playlist \
  --dump-json \
  --proxy "http://192.168.8.80:7894" \
  "ytsearch3:kotlin tutorial" > ~/tmp.txt




     */
}




