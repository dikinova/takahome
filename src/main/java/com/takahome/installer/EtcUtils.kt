package com.takahome.installer

import com.takahome.installer.SysUtils.envHome
import java.io.File
import java.net.URI

object EtcUtils {

    fun never2(s: String? = null): Nothing {
        //使用never2 是避免跟外部的同名函数混淆 导致编译错误。
        error("err87441 never $s")
    }

    fun never_todo(): Nothing = never2("todo81069")


    fun generatePassword(): String {
        val digits = ('0'..'9')
        val letters = ('a'..'z')
        val N = 5

        val chars: List<Char> = buildList {
            repeat(N) {
                add(digits.random())
            }
            add('-')
            repeat(N) {
                add(letters.random())
            }
        }

        return chars.joinToString("")
    }

    fun subEnv(files: List<File>, envKey: String, v: String, minCnt: Int = 1): Int {
        require(envKey.isNotBlank()) { "key must not be empty" }
        require('\n' !in v && '\r' !in v) {
            "value must not contain newline"
        }

        // 匹配：
        // KEY=xxx
        // KEY = xxx
        //   KEY=xxx
        // 不匹配注释行，也不匹配 KEY_EXTRA
        val regex = Regex(
            "(?m)^([ \\t]*)${Regex.escape(envKey)}[ \\t]*=.*$"
        )

        // 先读取并计算所有文件的替换结果
        val results = files.map { file ->
            val content = file.readText()

            val matches = regex.findAll(content).count()

            val newContent = regex.replace(content) { match ->
                val indentation = match.groupValues[1]
                "$indentation$envKey=$v"
            }

            Triple(file, newContent, matches)
        }

        val total = results.sumOf { it.third }

        // 要求至少匹配到一行
        require(total > 0) {
            "No matching environment variable found: $envKey"
        }

        // 写入修改后的文件
        results.forEach { (file, newContent, matches) ->
            if (matches > 0) {
                file.writeText(newContent)
            }
        }

        check(total >= minCnt) { "err86348 total too small. total:$total mincnt:$minCnt" }

        return total
    }

    fun parseURL(s: String) {
        /*

         */

        val url = "http://192.168.0.219:9450/dknova/takahome.git"

        val uri = URI(url)

        println(uri.scheme)    // http
        println(uri.host)      // 192.168.0.219
        println(uri.port)      // 9450
        println(uri.path)      // /dknova/takahome.git
        println(uri.userInfo)  // null
        println(uri.query)     // null
        println(uri.fragment)  // null
    }

    fun substitude_Prototype(files: List<File>, key: String, v: String): Int {
        /*
        用kotlin实现该函数。

        参数files 是文本文件集合
            除了空行和#开头的行 都是env文件格式 就是 abcd=xyzef 的格式。
            所有文件都是存在的。

        函数功能是
            遍历所有文件，找到其中以 $key 开头的行，将匹配的行，重新设置值为v（将本行的文本进行替换）
            至少匹配到一个

        函数返回 总共完成替换的行数。（要求至少匹配到一个）


        ai给我的结果更复杂，甚至考虑到缓存内容，最后再进行写入。
        表面上，这似乎很好很强大。
        但我认为，这给代码和结构增加了复杂性和很多细节。

         */
        return 0
    }

    fun trimLines(file: File) {
        val lines = file.readLines()
            .map { it.trim() }
        file.writeText(lines.joinToString("\n"))
    }


    /*

    写一个函数，处理1个文本文件。
    将文本文件每一行进行trim 然后保存即可。


    installer demo
    installer test
    installer simple



     */


//    fun parseSubcmd(args: Array<String>) {
//
//        val args = if (args.isEmpty()) listOf("simple", "demo") else args.toList()
//
//        val demoMode = args.getOrNull(1) == "demo"
//
//        val demoUseDummyData = false
//
//        when {
//            demoMode -> InstallAppIfc.curr = InstallAppIfc.demo10Profile()
//            else -> InstallAppIfc.curr = InstallAppIfc._prodProfile
//        }
//    }


    inline fun <T> T?.NN2(msg: String? = null): T {
        if (this == null) {
            error(msg ?: "err53871 NN ERROR")
        }
        return this
    }


    fun tmpScriptFile(script: String): File {
        val now = System.currentTimeMillis()
        val tmpDir = if (File("/tmp").exists()) "/tmp" else "${envHome}/tmp"
        val tmpScriptFile = File(tmpDir, "script_$now.fish")

        tmpScriptFile.parentFile.mkdirs()
        tmpScriptFile.writeText(script)
        check(tmpScriptFile.exists()){"err69041"}
        return tmpScriptFile
    }


    data class ScriptResult(
        val exitCode: Int,
        val stdout: String,
        val stderr: String,
    )


    inline fun String.trimToNull(): String? {
        if (this.trim().isBlank()) {
            return null
        }
        return this.trim()
    }

    fun File.listFilesAsList(): List<File> {
        //不会递归子目录。
        return this.listFiles()?.asList() ?: emptyList()
    }


}

