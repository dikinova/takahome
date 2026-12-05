@file:OptIn(ExperimentalAtomicApi::class)
@file:Suppress("SimplifyBooleanWithConstants", "KotlinConstantConditions")

package com.takahome.server.main

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.dkn.common.acommon.*
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.ccommon.mybeep
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.build_atsys_demo1
import com.dkn.z_taka_etc1.TTSLib
import com.dkn.z_taka_etc1.p42etc.WebClient
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder
import com.dkn.z_taka_etc1.p80ui_kmp.main_init_kmp
import com.takahome.installer.InstallAppIfc.Companion.RunLevel99_AllOK
import com.takahome.server.APPTITLE
import com.takahome.server.APPVERSION
import com.takahome.server.jcommon.configureThreadExceptionHandling
import com.takahome.server.jcommon.etc.ascii_art_logo_girl
import com.takahome.server.jcommon.etc.parseNumberWithSuffix
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.etc.app_work_tmp_dir
import com.takahome.server.p30service.pgsql.InitCommonParaIfc
import com.takahome.server.p33download.AppContext
import com.takahome.server.p33download.AppContext.Companion.getAppPara
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.app_ctx_parse_repo_level
import com.takahome.server.p33download.starter.mainInitDownloader
import com.takahome.server.p33download.starter.main_download_longrun
import com.takahome.server.p35parser.main_parser_longrun
import com.takahome.server.p35parser.starter.mainInitParser
import com.takahome.server.z_demo.App
import com.takahome.server.z_demo.ftest100
import com.takahome.server.z_taka_etc3.p44jkj.app_jkj_target_dir
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.example.project.p70ui.main_gui_app
import java.io.File
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.thread
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.minutes


enum class AppStarterSubcmd {

    hello,
    check,

    download,

    parser,


    v20TestDownload,
}

interface AppStarterParaIfc {

    fun subcmd(): String?


    fun isProd(): Boolean = false


    fun getBoolean(k: String): Boolean {
        AT3.unimplemented()
    }

    fun initLogger() {}


    companion object {


    }

}


fun startTakaServer(starterPara: AppStarterParaIfc) {


    fun initStep05() {
        print_ascii_logo()


        ISysBase.curr = ISysBase.build_atsys_demo1()

        run {
            when {
                starterPara.isProd() -> {
                    AT3._app_profile = "prod"
                }

                else -> {
                    AT3._app_profile = "dev"
                }
            }

            AT3._tmp_dir = app_work_tmp_dir()

            log_info("app profile: ${AT3._app_profile} instance: $appEnvInstance")
        }

        configureThreadExceptionHandling()

        run L配置全局scope@{
            // 为协程设置全局异常处理器
            val handler = CoroutineExceptionHandler { _, exception ->
                appLogger.warn("warn58957 Caught exception in coroutine", exception)
                exception.printStackTrace()
            }

            // 创建 CoroutineScope
            val crtScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + handler)
            AT3.corIoScope = crtScope
        }

        AT3.assure_assert_enabled_jvm()
    }


    //--------------------------------------------------------------

    fun isHello() = starterPara.subcmd() == AppStarterSubcmd.hello.name

    when {
        isHello() -> {}
        else -> {
            initStep05()
        }
    }

    val userId = getCurrentUserId()

    writeStampFile()


    when {

        starterPara.subcmd() == AppStarterSubcmd.hello.name -> {

            //测试 当前yserid

            val msga = """
                userId:${userId}
            """.trimIndent().trim()
            println(msga)


            val msg = "Hello from takahome version:$APPVERSION. ALLOK."
            println(msg)
//            log_info(msg)
            return

        }

        starterPara.subcmd() == "test" -> {

            while (true) {
                println("step test")
                //防止进程退出 可以保持docker容器运行
                thread_sleep(1.minutes)
            }
            return
        }


        starterPara.subcmd() == "test100" -> {
            ftest100()

            while (true) {
                println("step test100")
                //防止进程退出 可以保持docker容器运行
                thread_sleep(1.minutes)
            }

            return
        }

        starterPara.subcmd() == AppStarterSubcmd.v20TestDownload.name -> {

            mainInitPreparationCommon(buildInitCommonPara(false))


            return
        }


        /*

         */
        starterPara.subcmd() == AppStarterSubcmd.check.name -> {
            try {
                log_info("check begin")
                mainInitPreparationCommon(object : InitCommonParaIfc {
                    override val startDownloader: Boolean = false
                    override val startJobs: Boolean = false
                })

                log_info("check end ALLOK")
                exitProcess(0)
            } catch (e: Throwable) {
                appLogger.error(null, e)
                log_error("check end ERROR")
                exitProcess(99)
            }


        }


        starterPara.subcmd() == AppStarterSubcmd.download.name -> {

            mainInitPreparationCommon(buildInitCommonPara(startDownloader = true))

            mainInitDownloader()
            appSetRunLevel(RunLevel99_AllOK)

            val th = thread(start = true, isDaemon = true, name = "down") {
                main_download_longrun()
            }
            th.join()

            println("step26522")
        }

        starterPara.subcmd() == AppStarterSubcmd.parser.name -> {
            println("step parser")

            mainInitPreparationCommon(
                buildInitCommonPara(
                    startDownloader = getAppPara().dev_para_run_downloader
                )
            )

            if (appPara.dev_para_run_downloader) {
                mainInitDownloader()
                thread(start = true, isDaemon = true) {
                    main_download_longrun()
                }
            }

            if (true) {

                mainInitParser()

                appSetRunLevel(RunLevel99_AllOK)


                thread(start = true, isDaemon = true) {
                    main_parser_longrun()
                }.join()
            }

        }


        starterPara.getBoolean("wasm") -> {

            when {
                app_is_prod -> {
                    AT3.unimplemented()
                }

                else -> {

                    val run3 = true
                    when {
                        run3 -> {


                            //                            _app_ctx_run_level = EStartLevel.level100_fast

                            //                            MyAppContext._app_ctx = MyAppContext(
                            //                                fetch_files_url = WebClient.demo_35_fileurl,
                            //                            )

                            L必要的初始化检查@ run {
                                //检查 piper是否正确安装
                                //                                val f =
                                //                                    TTSLib.gen_tts_m4a_audio_file(IDkSingleBookBuilder.dkbm_TheLittlePrince.book_tts_title!!)
                                //                                f.delete()

                                //检查 jkj是否正确mount
                                //                                assert(app_jkj_target_dir().exists()) { "err41273" }

                                //初始化para数据
                                //                                assert(app_para.downMaxRate >= 0) { "err15301" }

                                //提前将全局变量初始化。防止并发的方式进行初始化。
                                //                                assert(app_ctx.repo_service.core_FGoodmp4.isNotEmpty()) { "err29000" }

                            }

                            //                            run {
                            ////                                fgen_books_202501()
                            ////                                AT.fail()
                            //                            }

                            main_init_kmp()


                            //                            main_gui_app()

                            //                            mybeep()
                        }

                        else -> {
                            AtSys.unimplemented()
                            application {
                                Window(onCloseRequest = ::exitApplication) {
                                    App()
                                }
                            }
                        }
                    }


                }
            }
        }

        starterPara.getBoolean("gui") -> {
            when {
                app_is_prod -> {
                    AT3.unimplemented()
                }

                else -> {

                    val run3 = true
                    when {
                        run3 -> {


                            app_ctx_parse_repo_level = EStartLevel.level100_fast

                            AppContext._current = AppContext(
                                fetch_files_url = WebClient.demo_35_fileurl,
                            )

                            L必要的初始化检查@ run {
                                //检查 piper是否正确安装
                                val f =
                                    TTSLib.gen_tts_m4a_audio_file(IDkSingleBookBuilder.dkbm_TheLittlePrince.book_tts_title!!)
                                f.delete()

                                //检查 jkj是否正确mount
                                assert(app_jkj_target_dir().exists()) { "err41273" }

                                //初始化para数据
                                ATAssert(appPara.down_max_rate.parseNumberWithSuffix() >= 0) { "err15301" }

                                //提前将全局变量初始化。防止并发的方式进行初始化。
                                //                            assert(app_ctx.repo_service_base.core_mp4s_sfi().count() >= 0) { "err29000" }

                            }

                            run {
                                //                                fgen_books_202501()
                                //                                AT.fail()
                            }

                            main_gui_app()

                            mybeep()
                        }

                        else -> {
                            application {
                                Window(onCloseRequest = ::exitApplication) {
                                    App()
                                }
                            }
                        }
                    }


                }
            }
        }


        else -> {
            println("no demo. exit.")
            assert(false)
        }
    }

}

private fun print_ascii_logo() {
    val h = "=".repeat(25)
    val msg = "$h ${APPTITLE.uppercase()} V${APPVERSION} appstart $h"
    if (true) {
        appLogger.warn("\n${ascii_art_logo_girl}\n$msg")
    }
}


private fun buildInitCommonPara(startDownloader: Boolean): InitCommonParaIfc {

    return object : InitCommonParaIfc {
        override val startDownloader: Boolean
            get() = startDownloader
    }
}

//kotlin如何獲取當前user id


fun getCurrentUserId(): Int {
    val process = ProcessBuilder("id", "-u")
        .redirectErrorStream(true)
        .start()

    val output = process.inputStream.bufferedReader().readText().trim()

    val exitCode = process.waitFor()
    check(exitCode == 0) { "err37870 Failed to get current UID" }

    return output.toInt()
}

//fun com.takahome.installer.main() {
//    println("UID = ${getCurrentUserId()}")
//}


fun writeStampFile() {
    /*
    写入一个临时文件 判断对目录下文件的读写权限。
     */
//    val s = AT3.dt_datetime_str_logger(noColon = true)
    val userId = getCurrentUserId()
    val ms = System.currentTimeMillis()
    //不要使用appDirLayout 因为会间接用到logger和AtSys单例。
    val file = File("/takahome/work/tmp/stamp_${ms}")
    file.parentFile.mkdirs()
    check(file.parentFile.exists() && file.parentFile.isDirectory) {
        "err40693 bad directory"
    }
    file.writeText("userId:$userId")
    check(file.exists() && file.length() > 0) { "err44915 stamp file error" }
    Thread.sleep(100)
    println("step13556 stamp ok. user:$userId")


}

/*
kotlin写一个函数 参数是file
调用ls -l 打印该文件的基本信息 stderr重定向到stdout
将stdout内容返回
 */


fun cmdLs(file: File): Pair<Int, String> {
    val process = ProcessBuilder("ls", "-lh", "-a", "--", file.absolutePath)
        .redirectErrorStream(true)
        .start()

    val output = process.inputStream.bufferedReader().use {
        it.readText()
    }

    val exitCode = process.waitFor()

    return Pair(exitCode, output)
}

