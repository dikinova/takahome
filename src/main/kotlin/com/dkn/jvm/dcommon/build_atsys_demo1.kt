package com.dkn.jvm.dcommon

import com.dkn.common.acommon.ISysBase
import com.dkn.common.acommon.dkn_log_error
import com.dkn.common.acommon.dkn_log_warn
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.log2_trace

fun ISysBase.Companion.build_atsys_demo1(): ISysBase {
    val at = object : ISysBase {
        override fun fepochMS(): Long {
            return AT3.fepochMS()
        }

        override fun log_trace(s: Any) {
            log2_trace(s)
        }

        override fun log_debug(s: Any) {
            log2_debug(s)
        }

        override fun log_info(s: Any) {
            log2_info(s)
        }

        override fun log_warn(s: Any) {
            dkn_log_warn(s)
//            TODO("Not yet implemented")
        }

        override fun log_error(s: Any) {
            dkn_log_error(s)
//            TODO("Not yet implemented")
        }
    }

    return at
}