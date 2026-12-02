package com.dkn.jvm.bcommon

import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import java.io.File
import java.time.Duration
import java.util.concurrent.atomic.AtomicLong

fun File.makedirsIfNotExist(): File {
    assert(this.exists().not() || this.isDirectory) { "err70936 $this" }
    if (this.exists().not()) {
        this.mkdirs()
    }
    ATAssert(this.exists()) { "err88028 dir not exists. $this" }
    return this
}

fun File.assure_dir_exists(msg: String? = null): File {
    AT2.assert_(this.isDirectory && this.exists()) {
        "err30707 bad directory: $msg $this"
    }
//    assert(this.isDirectory && this.exists()) { "err90480 $this" }
    return this
}

fun File.assure_file_exists(msg: String? = null): File {
    assert(this.isFile && this.exists()) { "err71156 $msg $this" }
    return this
}

fun tmp_file(ext: String = "tmp", prefix: String = "tmp-gen"): File {
    val tmpdir = AT3._tmp_dir.makedirsIfNotExist()

    L删除过期文件@ run {
        //删除早期创建的临时文件 24hour的期限
        val v24h = Duration.ofHours(24).toMillis()
        //10m的时长检查一次
        val v10m = Duration.ofMinutes(10).toMillis()
        val nowms = AT3.fepochMS()
        synchronized(_tmpfile_id) {
            if (_tmpfile_last_del + v10m < nowms) {
                _tmpfile_last_del = nowms
                //注意 listFiles()可能返回null！！
                tmpdir.listFiles()?.forEach { file ->
                    val mtime = file.lastModified()
                    if (mtime > 0 && mtime + v24h < nowms) {
                        file.deleteIgnoreError("step48834 mtime:$mtime v24h:$v24h nowms:$nowms")
                    }
                }
            } else {
                //do nothing
            }
        }
    }

    return File(
        tmpdir,
        "${prefix}_${AT3.fepochMS()}-${_tmpfile_id.getAndIncrement()}.$ext"
    )
}

private var _tmpfile_last_del = 0L
private val _tmpfile_id = AtomicLong(0)

//kotlin中 如何给File写一个扩展函数，可以
fun <T> File.delete_finally(auto_delete: Boolean = true, c: (File) -> T): T {

    try {
        return c(this)
    } finally {
        if (auto_delete && this.exists()) {
            sleep_milliseconds(_delete_delay)
            this.deleteIgnoreError()
        }
    }
}

fun tmp_multiple_files(ext: String = "tmp", n: Int = 1): List<File> {
    assert(n >= 1) { "err54813" }
    when {
        ext.contains(",") -> {
            assert(ext.split(",").size == n)
            val exts = ext.split(",")
            return (1..n).map { i -> tmp_file(ext = exts[i - 1]) }
        }

        else -> {
            return (1..n).map { tmp_file(ext = ext) }

        }
    }
}

fun <T> List<File>.delete_finally(
    auto_delete: Boolean = true,
    c: (List<File>) -> T,
): T {

    try {
        return c(this)
    } finally {
        if (auto_delete) {
            this.reversed().forEach { file ->
                if (file.exists()) {
                    sleep_milliseconds(_delete_delay)
                    file.deleteIgnoreError()
                }
            }
        }
    }
}

private val _delete_delay = 200
