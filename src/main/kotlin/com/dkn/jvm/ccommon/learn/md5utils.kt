package com.dkn.jvm.ccommon.learn

import org.apache.commons.codec.digest.DigestUtils
import java.io.File


fun calculateMD5_SizeLimit(file: File, size_lmt: Int): String {
    /*
    可以通过 size-lmt参数限制最多获取的字节数量。
    比如，用来给文件的头部1024个字节进行md5计算。

    java中 1个inputstream 我最多只需要其中100个字节 应该如何写？

     */

    assert(size_lmt in 1..1024 * 32)

    file.inputStream().use { fis ->
        val bs = fis.readNBytes(size_lmt)
        return DigestUtils.md5Hex(bs)
    }

}