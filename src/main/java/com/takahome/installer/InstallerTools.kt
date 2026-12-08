package com.takahome.installer

import com.takahome.installer.EtcUtils.NN2
import com.takahome.installer.EtcUtils.listFilesAsList
import com.takahome.installer.EtcUtils.trimToNull
import com.takahome.installer.SysUtils.userHomeDir
import com.takahome.installer.etc.TimeZoneUtils
import java.io.File
import java.lang.System.err
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.time.ZoneId
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.seconds


data class LangItemObj(val code: String, val title: String) {

    companion object {

        val langs by lazy {
            listOf(
                LangItemObj(code = "en-US", title = "English"),
                LangItemObj(code = "zh-CN", title = "Chinese Simplified"),
            )
        }
    }
}

object InstallerTools {


    fun eprintln(s: String) {
        err.println(s)
        Thread.sleep(1000)
    }

    fun checkUserinputHttpproxy(s: String?): String? {

        return null
    }

    fun File.canDoAll() = this.canRead() && this.canWrite() && this.canExecute()

    fun findUserOptionDir(): File {
        /*
        在home目录下找到一个目录名
        目录不存在
        或者目录存在，但是空目录

         */
        val homeDir = userHomeDir
        var n: Int = 10
        while (true) {
            val dirName = "takahome_${n}"
            val dir = File(homeDir, dirName)

            val good = !dir.exists()
                    || (dir.exists() && dir.isDirectory && dir.canDoAll() && dir.listFilesAsList().isEmpty())
            if (good) {
                return dir
            }
            n += 1
        }


    }

    fun findHttpProxy(): String? {
        val r = (
                System.getenv("https_proxy")
                    ?: System.getenv("http_proxy")
                ).trimToNull()

        return when {
            r != null && (r.startsWith("http://")
                    || r.startsWith("https://")) -> {
                r
            }

            else -> null
        }
    }


    fun readInstallConfig(para: UserInputParaIfc): InstallUserInputIfc {

        fun printLine() = println("=".repeat(60))

        val profile = InstallAppIfc.curr

        val timeSpanA = 2.seconds.inWholeMilliseconds

        fun sleepSpanA() = Thread.sleep(timeSpanA)


        // =========================
        // check volume
        // =========================
        while (profile.pmCheckVolume()) {

            fun removeVolumes() {
                profile.pmRemoveVolume()
                check(!profile.pmCheckVolume()) { "err35204 delete volumes failure" }
                println("step51334 remove volumes ok")
                sleepSpanA()

            }

//            if (para.allDefault) {
//                removeVolumes()
//                continue
//            }
            val input = when {
                para.allDefault -> {
                    "jj"
                }
                else -> {
                    val maZH = "疑似与项目相关的podman volume被发现"
                    val title = "Potential Podman volumes related to the project have been detected."

                    val mbZH =
                        "如果要继续使用本程序进行自动化的安装，则必须首先删除这些volumes。否则将退出安装程序。" +
                                "\n" +
                                "如果你是专家用户，并且已经对数据库系统进行定制修改 希望手动处理该问题，请输入no。" +
                                "如果你是普通用户，删除volumes不会造成任何数据损失，请输入yes。）"
                    val mb =
                        "To continue using this script for automated installation, you must first delete these volumes. Otherwise, the installer will exit." +
                                "\n" +
                                "If you are an advanced user who has customized the database system and wish to handle this issue manually, please enter 'no'." +
                                "\n" +
                                "If you are a regular user, deleting these volumes will not result in any data loss. Please enter 'yes'."

                    val inputKey = "Confirm deletion? (yes/no): "

                    println()
                    println(title)
                    printLine()
                    println(mb)

                    print(inputKey)

                    val input = readlnOrNull()?.trimToNull()
                        ?: throw RuntimeException("err13077 Console input has ended.")

                    input
                }
            }

            if (input.equals("jj")) {
                removeVolumes()
                continue
            }


            when {
                input.equals("yes", ignoreCase = true) -> {
                    removeVolumes()
                    continue
                }

                input.equals("no", ignoreCase = true) -> {
                    eprintln("step94645 user selected no, the installer will exit")
                    sleepSpanA()
                    exitProcess(32)
                }

                else -> {
                    eprintln("step38031 please input 'yes' or 'no'")
                    continue
                }
            }
        }


        // =========================
        // 1. Input and validate directory
        // =========================


        var directory: Path? = null

        while (directory == null) {

            val optDir: File = findUserOptionDir()


            val input = when {
                para.allDefault -> {
                    "jj"
                }

                else -> {
                    val title = "Please enter the installation directory."
                    /*
                            当前用户需要对该目录有完整的操作权限。目录如果已经存在，则必须是空目录。
                             */
                    val mbZH =
                        "Requirements: 当前用户需要对该目录有完整的操作权限。目录如果已经存在，则必须是空目录。当前系统的可用目录建议是 ${optDir}"

                    "你如果完全无法决定，那么在当前系统中你可以选择的目录可以是 /a/b/c/d"

                    val mb =
                        "Requirements: You can input any directory. But, the current user must have full access permissions to this directory. " +
                                "If the directory already exists, it must be empty. " +
                                "\n" +
                                "If you are unable to decide, you can input '${optDir}' as the directory on the current system."
                    val inputKey = "Installation directory: "

                    println()
                    println(title)
                    printLine()
                    println(mb)

                    print(inputKey)

                    /*
                            能否输入中文？ 需要测试
                             */
                    val input = readlnOrNull()?.trimToNull()
                        ?: throw RuntimeException("err13077 Console input has ended.")

                    input

                }
            }

            if (input.equals("jj")) {
                directory = optDir.toPath()
                continue
            }

            val path = try {
                Paths.get(input.trim())
            } catch (e: Exception) {
                eprintln("err11990 Invalid directory path. Please try again.")
                continue
            }

            if (!Files.exists(path)) {
                runCatching {
                    Files.createDirectories(path)
                    println("step27104 create directory $path")

                }.getOrElse { t ->
                    eprintln("err58978 create directory error Please try again. [${t.message}]")
                    continue
                }
            }

            check(Files.exists(path)) { "err89379" }

            if (!Files.isDirectory(path)) {
                eprintln("The specified path is not a directory. Please try again.")
                continue
            }

            val isEmpty = try {
                val dir = path.toFile()
                dir.listFilesAsList().isEmpty()
//                Files.list(path).use { stream ->
//                    !stream.findAny().isPresent
//                }
            } catch (e: Exception) {
                eprintln("Unable to read directory: ${e.message}")
                continue
            }

            if (!isEmpty) {
                eprintln("The directory is not empty. Please try again.")
                continue
            }

            directory = path
        }
        println("Directory validation successful: $directory")

        // =========================
        // 2. Input and validate port
        // =========================


        var port: Int? = null

        while (port == null) {

            val ports = SysUtils.findSequencelPorts(startPort = profile.portsSpan.first, n = profile.PortsLimitN)
                .also {
                    check(it.size == profile.PortsLimitN) { "err36689" }
                }

            val pa = profile.portsSpan.first
            val pb = profile.portsSpan.last

            val input = when {
                para.allDefault -> {
                    "jj"
                }
                else -> {
                    val mbZH = "Port range: $pa - $pb. " +
                            "\n" +
                            "If you are unable to decide, you can input '${ports.first()}' as the port on the current system."
                    val mb = mbZH

                    println()
                    println("Please enter an integer as the service port.")
                    printLine()
                    println(mb)
                    print("Service port: ")

                    val input = readLine()
                        ?: throw RuntimeException("Console input has ended.")

                    input
                }
            }

            if (input.equals("jj")) {
                port = ports.first()
                continue
            }

            val value = input.trim().toIntOrNull()

            if (value == null) {
                eprintln("Please enter a valid integer port.")
                continue
            }

            if (value !in profile.portsSpan) {
                eprintln("Port must be between $pa - $pb.")
                continue
            }

            val available = SysUtils.findSequencelPorts(startPort = value, n = profile.PortsLimitN).first() == value

            // Check whether the port can be bound
//            val available = !isTcpPortOccupied(value)

            if (!available) {
                eprintln("Port $value is already in use or cannot be bound. Please try again.")
                continue
            }

            port = value
        }
        println("Port validation successful: $port")


        /*
        语言
         */

        var language: LangItemObj? = null

        while (language == null) {

            val langStr = LangItemObj.langs.mapIndexed { i, item ->
                "(${i + 1}) ${item.code} ${item.title}"
            }.joinToString(", ")

//                .values().mapIndexed { i, item -> "(${i + 1})${item.name}" }

            val input = when {
                para.allDefault -> {
                    "jj"
                }
                else -> {
                    println()
                    println("Please select the language.")
                    printLine()
                    println("The languages currently supported by the system include: $langStr")
                    print("Input the language index: ")

                    val input = readLine()
                        ?: throw RuntimeException("Console input has ended.")
                    input
                }
            }

            if (input.equals("jj")) {
                language = LangItemObj.langs[1 - 1]
                continue
            }

            val value = input.trim().toIntOrNull()

            if (value == null || value !in 1..LangItemObj.langs.size) {
                eprintln("Please enter a valid integer.")
                continue
            }

            language = LangItemObj.langs[value - 1]
        }
        println("selection language  successful: $language")


        /*
        时区
         */

        var zoneId: String? = null

        while (zoneId == null) {

            val zoneDefault: ZoneId = ZoneId.systemDefault()
                .NN2("err42465")// LangItem.values().mapIndexed { i, item -> "(${i + 1})${item.name}" }

            val input = when {
                para.allDefault -> {
                    "jj"
                }
                else -> {
                    println()
                    println("Please select the timezone.")
                    printLine()
                    println("The system supports commonly used standard time zones. The current system time zone is '${zoneDefault.id}'.")
                    print("timezone: ")

                    val input = readLine()
                        ?: throw RuntimeException("err39616 Console input has ended.")
                    input
                }
            }

            if (input.equals("jj")) {
                zoneId = zoneDefault.id
                continue
            }

            val value = input.trim()

            val zid = runCatching {
                TimeZoneUtils.normalize(value)
            }.getOrElse { t ->
                eprintln("err49029 timezone is bad. please input again. [${t.message}]")
                continue
            }

            zoneId = zid
        }
        println("selection timezone  successful: $zoneId")


        /*
        网络代理
         */
        var httpProxy: String? = null

        InputHttpProxy@ while (httpProxy == null) {

            //缺省的值 从环境变量中获取
            val proxyDefaultStr = findHttpProxy()?.let {
                "The HTTPS proxy configured on the current system is `$it`."
            } ?: ""

            val input = when {
                para.allDefault -> {
                    "jj"
                }
                else -> {
                    val mbZH =
                        "Requirements: 必须是http代理 或者 https代理. 格式类似 http://192.168.0.66:2345。不支持socks proxy等。" +
                                "如果不需要代理 不填写直接回车即可. $proxyDefaultStr"

                    val mb =
                        "Requirements: Must be an HTTP or HTTPS proxy. The format should be similar to `http://192.168.0.66:2345`. " +
                                "SOCKS proxies and other proxy types are not supported." +
                                "\n" +
                                "If no proxy is required, simply press Enter without entering anything. " + proxyDefaultStr

                    println()
                    println("Please enter the HTTPS proxy.")
                    printLine()
                    println(mb)
                    print("HTTPS proxy: ")

                    val input = readlnOrNull()?.trimToNull()
                    input
                }
            }

            if (input.equals("jj")) {
                httpProxy = findHttpProxy() ?: ""
                continue
            }

            checkUserinputHttpproxy(input)?.let {
                eprintln(it)
                continue
            }

            httpProxy = input ?: ""
        }
        println("http proxy validation successful: $httpProxy")


        // =========================
        // 3. Return configuration
        // =========================

        return InstallUserInput(
            homeDir = directory,
            port = port,
            httpProxy = httpProxy,
            lang = language,
            zoneId = zoneId,
        )
    }


}

interface UserInputParaIfc {
    val allDefault: Boolean
}