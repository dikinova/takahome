package com.dkn.jvm.bcommon.file.scan

import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.ccommon.WTS_
import java.io.File

fun myLineSequence(file: File): Sequence<String> = sequence {
    /*
    注意 必须用完sequence 才会自动关闭资源
    只能使用一次。
    如果不读完，可以认为永久不会关闭（不能依赖GC关闭）。
     */
    val log = appLogger
    file.bufferedReader().use { reader ->
        log.debug(
            "step32789 read file seq begin. " +
                    "bytes:${file.length().WTS_} " + "file:${file}"
        )
        while (true) {
            val line = reader.readLine() ?: break
            yield(line)
        }
        log.debug(
            "step32789 read file seq end. " + "file:${file}"
        )
    }
}