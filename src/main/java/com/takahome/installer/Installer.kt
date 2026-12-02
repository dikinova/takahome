package com.takahome.installer

import com.takahome.installer.EtcUtils.generatePassword
import com.takahome.installer.EtcUtils.listFilesAsList
import com.takahome.installer.EtcUtils.subEnv
import com.takahome.installer.EtcUtils.tmpScriptFile
import com.takahome.installer.EtcUtils.trimLines
import com.takahome.installer.InstallerTools.InstallConfig
import com.takahome.installer.SysUtils.hiddenSudoRefresh
import com.takahome.installer.SysUtils.runFishFileSimple
import com.takahome.installer.SysUtils.userHomeDir
import com.takahome.installer.etc.mainPicocli
import java.io.File
import java.nio.file.Path
import kotlin.time.Duration.Companion.seconds


fun main(args: Array<String>) {
    /*
    本文件只能依赖自己本身。
    不能依赖任何第三方类库和本项目之中的其他源代码文件。

    installer如何发现新版本的存在？

    获取自己的文件的存在时间？
        build的时候 在代码中写入版本信息。或者build日期。或者写epoch时间是最准确的。
        然后跟 baseUrl/versions.txt文档内容对比，就可以发现是否有新的版本发布。



     */
    mainPicocli(args)


}


interface UserInputIfc {
    val homeDir: Path
    val port: Int
    val httpProxy: String

    val zoneId: String
}


fun f_step100(envMap: Map<String, String>) {
    // # install_simple_step100.fish
    val stepName = "install_simple_step100"
    val step = StepType.s100_build_image
    val profile = InstallAppIfc.curr
    val demo_filename = "install_simple_step100.fish"

    profile.printEnv(StepType.s100_build_image)

    Thread.sleep(3.seconds.inWholeMilliseconds)

    profile.stepScriptFile(step)?.let { file ->
        val result = runFishFileSimple(file, env = envMap)
        when {
            result == 0 -> println("step31799 $stepName run script all ok")

            else -> error("step58048 ${stepName} run script exit error. code:${result}")
        }
    }


}


fun f_step110_updateConfigFiles(envMap: Map<String, String>) {
    val profile = InstallAppIfc.curr
    val envIfc = EnvWrapperIfc.curr

    profile.printEnv(StepType.s110_edit)

    val takaDir: File = envIfc.tki_home_dir

    val envFiles = takaDir.listFilesAsList()
        .filter { it.isFile && it.name.endsWith(".env") }
    require(envFiles.isNotEmpty()) { "err89630 none env files" }
    envFiles.forEach { trimLines(it) }
    val fs = envFiles


    //--------------------

    subEnv(
        files = fs, envKey = "TKH_LAN_PORT", v = (envIfc.tki_port + 0).toString()
    )

    subEnv(
        files = fs, envKey = "TKH_WAN_PORT", v = (envIfc.tki_port + 1).toString()
    )

    subEnv(
        files = fs, envKey = "PGSQL_SERVER_PORT", v = (envIfc.tki_port + 2).toString()
    )

    subEnv(
        files = fs, envKey = "REDIS_SERVER_PORT", v = (envIfc.tki_port + 3).toString()
    )

    subEnv(
        files = fs, envKey = "SOLR_SERVER_PORT", v = (envIfc.tki_port + 4).toString()
    )

    //todo user input tz
    subEnv(files = fs, envKey = "TZ", v = envIfc.tki_tz)

    //todo user input password?no!!
    subEnv(
        files = fs, envKey = "TKH_PASSWORD", v = envIfc.tki_password
    )


    subEnv(
        files = fs, envKey = "TKH_HTTP_PROXY", v = envIfc.tki_proxy
    )

    val tkhHome = File(takaDir, "container")
    tkhHome.mkdirs()
    subEnv(
        files = fs, envKey = "TKH_HOME", v = tkhHome.absolutePath
    )

    val tkhSave = envIfc.tki_save_dir
    tkhSave.mkdirs()
    subEnv(
        files = fs, envKey = "TKH_SAVE", v = tkhSave.absolutePath
    )

    val tkhUserData = File(takaDir, "user_data")
    subEnv(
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
    val stepName = "install_simple_step120"
    val step = StepType.s120_start_container

    val profile = InstallAppIfc.curr

    profile.printEnv(step)

    Thread.sleep(3.seconds.inWholeMilliseconds)

    profile.stepScriptFile(step)?.let { file ->
        val result = runFishFileSimple(file, env = envMap)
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
        hiddenSudoRefresh()
    }

    val envIfc = EnvWrapperIfc.curr

    when {
        profile.subCmd == "build" -> {
            val envMap = profile.envMap()

            println("step83428 step100 start")
            f_step100(envMap)

        }

        else -> {
            val config: InstallConfig = profile.readInstallConfig()
            println("step31027 input value: $config")

            profile.inputProperties(config, password = generatePassword())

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

fun downloadInstallScripts() {
    /*
    最新版本的github url
    直接下载

     */

    val tp = InstallAppIfc.demo10Profile()


    fun download(url: String, fname: String) {
        val script = $$"""
            
function curl_download
    set -l url "$argv[1]"
    set -l output "$argv[2]"
    echo "url:$url output:$output"
    curl -fL --retry 5 --retry-delay 2 \
        -o "$output" "$url"
    or return $status
end
            
mkdir -p "$HOME/tmp" && cd "$HOME/tmp" &&\
rm -f "$$fname" &&\
curl_download "$$url" "$$fname"
or exit 56
            
        """.trimIndent()

        SysUtils.runFishFileSimple(tmpScriptFile(script = script)).let {
            check(it == 0) { "err96052 download script error $url" }
            check(File(userHomeDir, "tmp/$fname").exists()) { "err10781 download script error $url" }


        }

    }

    val downloadBaseUrl = tp.downloadBaseUrl
    val url100: String = "$downloadBaseUrl/${tp.fname_step100}"
    val url120: String = "$downloadBaseUrl/${tp.fname_step120}"

    download(url = url100, fname = tp.fname_step100)
    download(url = url120, fname = tp.fname_step120)

    check(tp.fishFileStep100.exists() && tp.fishFileStep120.exists()) { "err43267 fish file error" }


}


/*

export tki_proxy=""
export tki_port=123
export tki_work_dir=~/abc/def
export tki_save_dir=~/taka-save-data
java -jar takahome_installer.jar simple

 */

