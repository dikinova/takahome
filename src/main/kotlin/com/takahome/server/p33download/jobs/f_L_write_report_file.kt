@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.jobs

//import com.dkn.bcommon.old.logOLD
import kotlin.concurrent.atomics.ExperimentalAtomicApi


class ReportState(
    @Volatile var du_info: String = "",
    @Volatile var du_info_cmd: String = "",
    @Volatile var df_info: String = "",
    @Volatile var df_info_cmd: String = "",

    @Volatile var report_ctt: String = "",

    ) {

    /*

    @Volatile 保证多个线程之间对引用的可见性。
    多个字段之间没有高度关联 所以不需要atomic。

     */


    companion object {
        val curr by lazy { ReportState() }
    }
}


fun String.prefixLines(s: String) = this.lineSequence().map { s + it }.joinToString("\n")
val PRE_State = "STT "