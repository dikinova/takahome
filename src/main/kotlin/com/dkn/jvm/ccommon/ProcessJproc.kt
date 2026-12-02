package com.dkn.jvm.ccommon

import com.dkn.jvm.server.process.ProcessResult
import org.example.project.etc.StreamGobbler
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

abstract class ProcessJproc {

    private fun faa(iss: InputStream): String {

        val br = BufferedReader(InputStreamReader(iss, Charsets.UTF_8)).lines()
            .toList()
            .joinToString("\n")
        return br
//            iss.use {
//                val bs = it.readBytes()
//                stdoutstr = bs.toString(Charsets.UTF_8)
//                return stdoutstr
//            }
    }


    fun _run_process_bbb_bad(cmd: String, verbose: Boolean, encoding: String?): ProcessResult {

        val isWindows = false
        val homeDirectory = "/mnt/f"


        var stdout: String = ""
        var stderr: String = ""


        var exitCode: Int = -999

        val future = executorService.submit {
            val process = if (isWindows) {
                Runtime.getRuntime()
                    .exec(String.format("cmd.exe /c dir %s", homeDirectory))
            } else {
                Runtime.getRuntime().exec(cmd)
            }

            stdout = faa(process.inputStream)
            stderr = faa(process.errorStream)

            exitCode = process.waitFor()

        }


        future.get(10, TimeUnit.SECONDS)

        val pr = ProcessResult(
            cmd_id = 1, uuid = "abc", command = cmd,
            code = exitCode, stdout = stdout, stderr = stderr
        )
        return pr
    }

    fun _run_process_bbb(cmd: String, verbose: Boolean, encoding: String?): ProcessResult {

        val isWindows = false
        val homeDirectory = "/mnt/f"
        val process = if (isWindows) {
            Runtime.getRuntime()
                .exec(String.format("cmd.exe /c dir %s", homeDirectory))
        } else {
            Runtime.getRuntime().exec(cmd)
        }

        var stdout: String = ""
        var stderr: String = ""

        fun faa(iss: InputStream): String {

            val br = BufferedReader(InputStreamReader(iss, Charsets.UTF_8)).lines()
                .toList()
                .joinToString("\n")
            return br
//            iss.use {
//                val bs = it.readBytes()
//                stdoutstr = bs.toString(Charsets.UTF_8)
//                return stdoutstr
//            }
        }

        val future = executorService.submit {
            stdout = faa(process.inputStream)
            stderr = faa(process.errorStream)
        }

        val exitCode = process.waitFor()

        future.get(10, TimeUnit.SECONDS)

        val pr = ProcessResult(
            cmd_id = 1, uuid = "",
            command = cmd,
            code = exitCode, stdout = stdout, stderr = stderr
        )
        return pr
    }


    companion object {

        lateinit var executorService: ExecutorService//? = Executors.newFixedThreadPool(3)


        @Throws(
            Exception::class,
        )
        fun _test_simple_a() {
            val isWindows = false
            val homeDirectory = "/mnt/f"
            val process = if (isWindows) {
                Runtime.getRuntime()
                    .exec(String.format("cmd.exe /c dir %s", homeDirectory))
            } else {
                Runtime.getRuntime()
                    .exec(String.format("/bin/sh -c ls %s", homeDirectory))
            }
            val streamGobbler =
                StreamGobbler(process.inputStream) { x: String? ->
                    println("linee")
                    println(x)
                }
            val executorService = Executors.newFixedThreadPool(3)

            val future = executorService.submit(streamGobbler)

            val exitCode = process.waitFor()

            //        assertDoesNotThrow(() -> future.get(10, TimeUnit.SECONDS));
            future[10, TimeUnit.SECONDS]
            assert(0 == exitCode)

            //        assertEquals(0, exitCode);
            executorService.shutdown()

            println("ALL OK")
        }
    }
}