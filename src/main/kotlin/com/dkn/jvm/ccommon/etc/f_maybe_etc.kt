package com.dkn.jvm.ccommon.etc

import com.dkn.jvm.bcommon.log_errorold
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import org.apache.commons.io.FileUtils
import java.io.File

fun f_maybe_仅仅touch文件(cfg: ConfigUnknownCIfc, a: File, b: File) {
    try {
        if (cfg.dev_写入真实数据) {
            FileUtils.copyFile(a, b)
        } else {
            FileUtils.touch(b)
        }
    } catch (t: Throwable) {
        log_errorold("err544 copy file. $a $b")
        log_errorold(t)
        throw t
    }

}