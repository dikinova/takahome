package com.dkn.common.acommon

import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
data class RecordLogItem(
    val key: String,
    var cnt: AtomicLong,
    var msg: String? = null,
) {

    val last_msgs = mutableListOf<String>()

    val value get() = cnt.load()

    //    private fun tostr2() = "key:$key cnt:$cnt ${if (msg != null) "msg:$msg" else ""}"
    fun toStrSimple(): String {
        return "key:$key " +
                "cnt:$cnt " +
                "${msg?.let { "msg:$msg" } ?: ""}"
    }

    fun add_last_msgs(m: String) {
        last_msgs.add(m)
        while (true) {
            if (last_msgs.size <= msg_size_lmt) {
                break
            }
            last_msgs.removeFirst()
        }
    }

    fun log_info(msg: String = ""): RecordLogItem {
        AtSys.log_info("${toStrSimple()} $msg".trim())
        return this
    }

    companion object {
        private val msg_size_lmt = 3
    }
}