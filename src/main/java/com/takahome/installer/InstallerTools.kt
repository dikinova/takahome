package com.takahome.installer

//import com.dkn.jvm.dcommon.AT3
import com.takahome.installer.EtcUtils.never
import com.takahome.installer.EtcUtils.trimToNull
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths


interface UserInputHandleIfc {
    fun readInstallConfig(): InstallerTools.InstallConfig

}

object InstallerTools {

    fun checkUserinputHttpproxy(s: String?): String? {

        return null
    }

    data class InstallConfig(
        override val homeDir: Path,
        override val port: Int,
        override val httpProxy: String,
        override val zoneId: String,
    ) : UserInputIfc

    fun findUserOptionDir(): File {
        /*
        在home目录下找到一个目录名
        目录不存在

         */
        val homeDir = File(System.getenv("HOME"))
        var n: Int = 100
        while (true) {
            Thread.sleep(50)
            val now = System.currentTimeMillis()
//            val dayn: Long = now / 1.days.inWholeMilliseconds
            val dirName = "takahome_${n}"
            val dir = File(homeDir, dirName)
            if (!dir.exists()) {
                return dir
            }
            n += 1
        }


    }


    fun readInstallConfig(): InstallConfig {

        // =========================
        // 1. Input and validate directory
        // =========================


        var directory: Path? = null

        while (directory == null) {

            val optDir = findUserOptionDir()

            println()
            println("Please enter the installation directory.")
            println("Example: /data/takahome 系统中可用目录建议: ${optDir}")
            println(
                "Requirements: The directory must exist and be empty." +
                        "该目录可以不存在，如果存在则必须是空目录。必须具备读写权限。"
            )
            print("Installation directory: ")

            val input = readLine()?.trimToNull()
                ?: throw RuntimeException("Console input has ended.")

            val path = try {
                Paths.get(input.trim())
            } catch (e: Exception) {
                println("Invalid directory path. Please try again.")
                continue
            }

            if (!Files.exists(path)) {
                runCatching {
                    Files.createDirectories(path)
                    println("step27104 create directory $path")

                }.onFailure { t ->
                    System.err.println("err58978 create directory error. Please try again. 重新设置目录.")
                    continue
                }
//                println("Directory does not exist. Please try again.")
//                continue
            }

            if (!Files.isDirectory(path)) {
                println("The specified path is not a directory. Please try again.")
//                continue
            }

            val isEmpty = try {
                Files.list(path).use { stream ->
                    !stream.findAny().isPresent
                }
            } catch (e: Exception) {
                println("Unable to read directory: ${e.message}")
                continue
            }

            if (!isEmpty) {
                println("The directory is not empty. Please try again.")
                continue
            }

            directory = path
            println("Directory validation successful: $directory")
        }

        // =========================
        // 2. Input and validate port
        // =========================

        val profile = InstallAppIfc.curr

        var port: Int? = null

        while (port == null) {

            val ports = SysUtils.findSequencelPorts(startPort = profile.portsSpan.first, n = profile.PortsLimitN)
                .also {
                    check(it.size == profile.PortsLimitN) { "err36689" }
                }

            println()
            println("Please enter the service port.")
            println("Port range: 3000 - 65000. 系统中可用端口建议: ${ports.first()}")
            print("Service port: ")

            val input = readLine()
                ?: throw RuntimeException("Console input has ended.")

            val value = input.trim().toIntOrNull()

            if (value == null) {
                println("Please enter a valid integer port.")
                continue
            }

            if (value !in 3000..65000) {
                println("Port must be between 1 and 65000.")
                continue
            }

            val available = SysUtils.findSequencelPorts(startPort = value, n = profile.PortsLimitN).first() == value

            // Check whether the port can be bound
//            val available = !isTcpPortOccupied(value)

            if (!available) {
                println("Port $value is already in use or cannot be bound. Please try again.")
                continue
            }

            port = value
            println("Port validation successful: $port")
        }


        var httpproxy: String? = null

        InputHttpProxy@ while (httpproxy == null) {

            println()
            println("Please enter the http proxy.")
            println("Example: http://192.168.0.66:2345 支持http 或者https协议")
            println(
                "Requirements: 不支持socks proxy等。必须是http代理 or https代理。" +
                        "如果不需要代理 不填写直接回车即可"
            )
            print("http proxy: ")

            val input = readlnOrNull()?.trimToNull()

            checkUserinputHttpproxy(input)?.let {
                System.err.println(it)
                continue
            }

            httpproxy = input ?: ""

            println("http proxy validation successful: $httpproxy")
        }


        // =========================
        // 3. Return configuration
        // =========================

        return InstallConfig(
            homeDir = directory,
            port = port,
            httpProxy = httpproxy,
            zoneId = never(),
        )
    }


}