package com.dkn.jvm.dcommon

import java.util.*

object OSUtils {
    private val OS = System.getProperty("os.name").lowercase(Locale.getDefault())

    val isLinux: Boolean
        get() = OS.contains("linux")

    val isWindows: Boolean
        get() = OS.contains("windows")

    val isMac: Boolean
        get() = OS.contains("mac")
}
