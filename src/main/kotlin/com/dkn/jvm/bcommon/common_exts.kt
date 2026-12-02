@file:Suppress("LocalVariableName", "FunctionName")

package com.dkn.jvm.bcommon

import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.github.houbb.heaven.util.util.RandomUtil
import com.google.common.base.CharMatcher
import java.io.File
import kotlin.time.Duration


fun Sequence<SimpleFileItemJava>.to_editor_lines_c(): String {
    return this.map { it.file }.to_editor_lines_b()
}

fun Sequence<File>.to_editor_lines_b(): String {
    var c = 0
    val r = this.joinToString("\n") {
        c += 1
        it.absolutePath
    }
    return "size:${c}\n$r\n"
}


fun File.to_SimpleFileItemJava(idx: Int = -1): SimpleFileItemJava {
    val file = this
    val flen = file.length()
    val isfile = file.isFile
    val ext = file.extension
    val mtime = file.lastModified()

    val di = SimpleFileItemJava(
        name = file.name,
        idx = idx,
        length = flen,
        isNormalFile = isfile,
//        isDir = if (isfile) false else file.isDirectory,
        ext = ext,// if (isfile) ext else null,
        mtime = mtime,
        path = file.path
    )
    return di
}

val File.nameWithoutExt_all
        : String
    get() {
        val Dot = "."
        return this.name.split(Dot, limit = 2)[0]
//    var r=this.nameWithoutExtension
//    while(true){
//        if (Dot !in r) {
//            return r
//        }
//        r=r.split(Dot)
//    }
//
//    return ""
    }


fun f_wait_simple_a(
    wait_max: Long,
    wait_ms: Long = 500,
    assure_ok_msg: String? = null,
    cb: () -> Boolean,
): Boolean {
    assert(wait_max > 0 && wait_ms > 0)
    val start = System.currentTimeMillis()
    Thread.sleep(wait_ms)
    while (true) {
        if (System.currentTimeMillis() > start + wait_max) {
            if (assure_ok_msg != null) {
                throw RuntimeException("err83 $assure_ok_msg")
            } else {
                return false
            }
        }
        val r = cb()
        if (r) {
            Thread.sleep(wait_ms)
            return true
        }
        Thread.sleep(wait_ms)

    }
}


fun Char.isAscii() = CharMatcher.ascii().matchesAllOf(this.toString())


fun random_number_str(length: Int = 8): String = RandomUtil.randomNumber(length)




fun sleep_milliseconds(n: Int) {
    sleep_milliseconds(n.toLong())
}

fun thread_sleep(dur: Duration) {
    sleep_milliseconds(dur.inWholeMilliseconds)
}

fun sleep_milliseconds(n: Long) {
    Thread.sleep(n)
}