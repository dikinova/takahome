package com.takahome.server.p30service.pgsql

import com.dkn.jvm.bcommon.appIsProd
import com.dkn.jvm.bcommon.appLogger


fun <T> profileValue(prod: T, dev: T? = null): T {
    return if (appIsProd) prod else (dev ?: prod)
}



fun catchFileSystemException(cb: () -> Unit) {
    try {
        cb()
    } catch (e: FileSystemException) {
        appLogger.warn("warn55288 ${e.message}", e)
    }
}



