package com.takahome.installer

import java.io.File
import java.net.BindException
import java.net.ServerSocket
import java.util.concurrent.CompletableFuture
import kotlin.io.println
import kotlin.io.readBytes
import kotlin.use

object SysUtils {

    val userHomeDir: File by lazy {
        /*

        System.getProperty("user.home")
        System.getenv("HOME")
        发部分情况是一致的。
        但两者来源不同 如果要修改 都是可以通过程序来修改的

         */

        File(System.getProperty("user.home"))
    }
    val envHome: String get() = userHomeDir.absolutePath//  System.getenv("HOME").NN()


    tailrec fun findSequencelPorts(startPort: Int, n: Int): List<Int> {
        require(startPort in 1000..65500) { "err86035 bad port $startPort" }
        require(n in 1..9) { "err75874 $n" }

        val occupied: Int? = (0..<n)
            .map { startPort + it }
            .firstOrNull {
                isTcpPortOccupied(it)
            }

        if (occupied == null) {
            return (0..<n).map { startPort + it }.toList()
        } else {
            return findSequencelPorts(startPort + 10, n)
        }

    }


    /**
     * 判斷本機 TCP 端口是否被占用
     *
     * @return true 端口已被占用，false 端口可以綁定
     */
    fun isTcpPortOccupied(port: Int, n: Int = 1): Boolean {
        require(port in 1..65535) {
            "err77807 Invalid TCP port: $port"
        }
        require(n == 1) { "err16207" }

        when {
            n == 1 -> {
                return try {
                    ServerSocket(port).use {
                        false
                    }
                } catch (e: BindException) {
                    true
                }
            }

            else -> error("err24324")
        }


    }


    fun runFishFile(scriptFile: File): EtcUtils.ScriptResult {
        val process = ProcessBuilder("fish", scriptFile.absolutePath).start()

        // 同时读取 stdout / stderr，避免缓冲区塞满导致进程阻塞
        val stdoutFuture = CompletableFuture.supplyAsync {
            process.inputStream.readBytes().toString(Charsets.UTF_8)
        }

        val stderrFuture = CompletableFuture.supplyAsync {
            process.errorStream.readBytes().toString(Charsets.UTF_8)
        }

        val exitCode = process.waitFor()

        return EtcUtils.ScriptResult(
            exitCode = exitCode,
            stdout = stdoutFuture.get(),
            stderr = stderrFuture.get(),
        )
    }

    fun runFishFileSimple(
        scriptFile: File,
        workingDir: File = scriptFile.parentFile,
        env: Map<String, String> = emptyMap()
    ): Int {
        val process = ProcessBuilder("fish", scriptFile.absolutePath)
            .apply {
                directory(workingDir)
                environment().putAll(env)
            }
            .inheritIO()
            .start()

        val exitCode = process.waitFor()

        println("step41167 exit code: $exitCode")
        return exitCode
    }

//    fun runFishFileSimple(scriptFile: File, env: Map<String, String> = emptyMap()): Int {
//
//        val process = ProcessBuilder("fish", scriptFile.absolutePath)
//            .apply {
//                environment().putAll(env)
//            }
//            .inheritIO()
//            .start()
//
//        val exitCode = process.waitFor()
//
//        println("step41167 exit code: $exitCode")
//        return exitCode
//    }


    /*
    如果sudo的授權時間是跟据終端計算 那麽java應用中 可否用後臺綫程執行sudo -n -v來延續有效時間？
     */

    fun hiddenSudoRefresh(): Thread {
        if (false) {

            // 先讓用戶輸入一次密碼
            //        在 sudo 授權有效期內執行 sudo -v，通常不會要求用戶再次輸入密碼。
            val authProcess = ProcessBuilder("sudo", "-v")
                .inheritIO()
                .start()

            if (authProcess.waitFor() != 0) {
                throw RuntimeException("sudo authentication failed")
            }
        }

        // 後臺定期刷新 sudo 授權
        val keepAlive = Thread {
            while (!Thread.currentThread().isInterrupted) {
                try {
                    Thread.sleep(60_000)

                    val process = ProcessBuilder("sudo", "-n", "-v")
                        .inheritIO()
                        .start()

                    val exitCode = process.waitFor()

                    if (exitCode != 0) {
                        System.err.println("sudo authorization refresh failed")
                        break
                    }

                } catch (e: InterruptedException) {
                    Thread.currentThread().interrupt()
                    break
                } catch (e: Exception) {
                    e.printStackTrace()
                    break
                }
            }
        }

        keepAlive.isDaemon = true
        keepAlive.name = "sudo-keepalive"
        keepAlive.start()

        return keepAlive
    }

}