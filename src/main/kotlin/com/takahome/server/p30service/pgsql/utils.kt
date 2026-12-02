package com.takahome.server.p30service.pgsql

import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.appLogger


fun <T> profileValue(prod: T, dev: T? = null): T {
    return if (app_is_prod) prod else (dev ?: prod)
}



fun catchFileSystemException(cb: () -> Unit) {
    try {
        cb()
    } catch (e: FileSystemException) {
        appLogger.warn("warn55288 ${e.message}", e)
    }
}



