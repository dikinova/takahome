package com.takahome.server.p35parser.etc

import com.dkn.jvm.bcommon.appLogger
import java.nio.charset.Charset

object PrintJvmEncoding {
    @JvmStatic
    fun print_envs() {
        // 获取 file.encoding (控制 Java 内部默认字符集/文件内容读写编码)
        val fileEncoding = System.getProperty("file.encoding")


        // 获取 sun.jnu.encoding (控制 Java 与操作系统底层交互时的文件路径/环境变量编码)
        val sunJnuEncoding = System.getProperty("sun.jnu.encoding")

        // 也可以获取 Java 运行时默认的 Charset 对象
        val defaultCharset = Charset.defaultCharset().displayName()

        fun println(s: String) = appLogger.info(s)

        println("==========================================")
        println("file.encoding    : " + fileEncoding)
        println("sun.jnu.encoding : " + sunJnuEncoding)
        println("Default Charset  : " + defaultCharset)
        println("==========================================")
    }
}