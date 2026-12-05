package com.takahome.installer

import com.takahome.installer.EtcUtils.listFilesAsList
import java.io.File
import kotlin.time.Duration.Companion.seconds

fun f_step100(envMap: Map<String, String>) {
    /*
    下载功能（已经去掉）

    准备文件系统 tki_home_dir目录之下

     */
    // # install_simple_step100.fish
    val stepName = "install_simple_step100"
    val step = StepType.s100_build_image
    val profile = InstallAppIfc.curr

    profile.printEnv(StepType.s100_build_image)

    Thread.sleep(3.seconds.inWholeMilliseconds)

    profile.stepScriptFile(step)
        ?.let { file ->
            //设置workingDir 如此 可以方便step100等脚本共享一些代码或者函数。
            //但是 经过验证 这个workingDir似乎并没有起到预期的作用。因此目前在step100脚本中无法使用source
            val result = SysUtils.runFishFileSimple(
                scriptFile = file,
                workingDir = file.parentFile,
                env = envMap
            )
            when {
                result == 0 -> println("step31799 $stepName run script all ok")

                else -> error("step58048 ${stepName} run script exit error. code:${result}")
            }
        }


}


fun f_step110_updateConfigFiles(envMap: Map<String, String>) {
    /*
    准备所有的静态文件。包括env文件 compose文件等等。

    目的是替换env文件中的环境变量


     */
    val profile = InstallAppIfc.curr
    val envIfc = EnvWrapperIfc.curr

    profile.printEnv(StepType.s110_edit)

    val takaDir: File = envIfc.tki_home_dir

    val envFiles = takaDir.listFilesAsList()
        .filter { it.isFile && it.name.endsWith(".env") }
    require(envFiles.isNotEmpty()) { "err89630 none env files" }
    envFiles.forEach { EtcUtils.trimLines(it) }
    val fs = envFiles


    //--------------------

    EtcUtils.subEnv(
        files = fs, envKey = "TKH_LAN_PORT", v = (envIfc.tki_port + 0).toString()
    )

    EtcUtils.subEnv(
        files = fs, envKey = "TKH_WAN_PORT", v = (envIfc.tki_port + 1).toString()
    )

    EtcUtils.subEnv(
        files = fs, envKey = "PGSQL_SERVER_PORT", v = (envIfc.tki_port + 2).toString()
    )

    EtcUtils.subEnv(
        files = fs, envKey = "REDIS_SERVER_PORT", v = (envIfc.tki_port + 3).toString()
    )

    EtcUtils.subEnv(
        files = fs, envKey = "SOLR_SERVER_PORT", v = (envIfc.tki_port + 4).toString()
    )

    //
    EtcUtils.subEnv(files = fs, envKey = "TKH_LANG", v = profile.userInput!!.lang.code)

    //todo user input tz
    EtcUtils.subEnv(files = fs, envKey = "TZ", v = envIfc.tki_tz)

    //todo user input password?no!!
    EtcUtils.subEnv(
        files = fs, envKey = "TKH_PASSWORD", v = envIfc.tki_password
    )


    EtcUtils.subEnv(
        files = fs, envKey = "TKH_HTTP_PROXY", v = envIfc.tki_proxy
    )

    val tkhHome = File(takaDir, "container")
    tkhHome.mkdirs()
    EtcUtils.subEnv(
        files = fs, envKey = "TKH_HOME", v = tkhHome.absolutePath
    )

    val tkhSave = envIfc.tki_save_dir
    tkhSave.mkdirs()
    EtcUtils.subEnv(
        files = fs, envKey = "TKH_SAVE", v = tkhSave.absolutePath
    )

    val tkhUserData = File(takaDir, "user_data")
    EtcUtils.subEnv(
        files = fs, envKey = "TKH_USER_DATA", v = tkhUserData.absolutePath
    )


    /*

        替换文件

        database.env文件
        PGSQL_SERVER_PORT=开头的行 必然存在1个 替换值 port
        redis-port
        solr-port

        pwd？

        时区是？

     */

}


fun f_step120(envMap: Map<String, String>) {
    /*
    这一步的目的是运行120脚本 完成系统的启动。

     */
    val stepName = "install_simple_step120"
    val step = StepType.s120_start_container

    val profile = InstallAppIfc.curr

    profile.printEnv(step)

    Thread.sleep(3.seconds.inWholeMilliseconds)

    profile.stepScriptFile(step)
        ?.let { file ->
            val result = SysUtils.runFishFileSimple(
                scriptFile = file,
                workingDir = file.parentFile,
                env = envMap
            )
            when {
                result == 0 -> println("step31799 $stepName run script all ok")
                else -> error("step58048 ${stepName} run script exit error. code:${result}")
            }
        }


}

fun mainRun() {

    val profile = InstallAppIfc.curr

    println("takahome Installer Version:${profile.version}")
    println("args number: ${"xx"} version:${profile.version}")

    if (true) {
        SysUtils.hiddenSudoRefresh()
    }

    val envIfc = EnvWrapperIfc.curr

//    envIfc.getProp("tki_script_dir").NN("err27286 must set env:tki_script_dir")

    //todo downloader.fish在末尾尝试直接运行jar 将该脚本保存到本地 然后再运行。最后运行jar。如此看是否能正常运行。


    when {
        profile.subCmd == SubCmdType.build -> {
            val envMap = profile.envMap()

            println("step83428 step100 start")
            f_step100(envMap)

        }

        profile.subCmd == SubCmdType.simple -> {

            val config: InstallUserInputIfc = profile.readInstallConfig()
            println("step31027 input value: $config")

            profile.inputProperties(config, password = EtcUtils.generatePassword())

            envIfc.check()

            val envMap = profile.envMap()

            if (StepType.s100_build_image !in profile.ignoreSteps) {
                println("step76207 step100 start")
                f_step100(envMap)
            }

            if (StepType.s110_edit !in profile.ignoreSteps) {
                println("step28001 step110 start")
                f_step110_updateConfigFiles(envMap)
            }

            if (StepType.s120_start_container !in profile.ignoreSteps) {
                println("step28001 step120 start")
                f_step120(envMap)
            }

            run {
                val msg = """
            
takahome dir: ${envIfc.tki_home_dir}            
password:${envIfc.tki_password}           

open takahome: 
http://localhost:${envIfc.tki_port}/takahome/public/hello
            
        """.trimIndent().trim()
                println(msg)
            }
        }

        else -> {
            val config: InstallUserInputIfc = profile.readInstallConfig()
            println("step31027 input value: $config")

            profile.inputProperties(config, password = EtcUtils.generatePassword())

            envIfc.check()


            val envMap = profile.envMap()


            if (StepType.s100_build_image !in profile.ignoreSteps) {
                println("step76207 step100 start")
                f_step100(envMap)
            }



            if (StepType.s110_edit !in profile.ignoreSteps) {
                println("step28001 step110 start")
                f_step110_updateConfigFiles(envMap)
            }

            if (StepType.s120_start_container !in profile.ignoreSteps) {
                println("step28001 step120 start")
                f_step120(envMap)
            }

            run {
                val msg = """
            
takahome dir: ${envIfc.tki_home_dir}            
password:${envIfc.tki_password}           

open takahome: 
http://localhost:${envIfc.tki_port}/takahome/public/hello
            
        """.trimIndent().trim()
                println(msg)
            }
        }
    }


    //---------------------------------------

    println("step76976 installer main end all ok")
}