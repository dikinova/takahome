//@file:JvmName("Build_atsys_demo_jvmKt")

package com.dkn.jvm.dcommon

import com.dkn.common.acommon.SysBaseIfc
import com.dkn.common.acommon.dkn_log_error
import com.dkn.common.acommon.dkn_log_warn
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.log2_trace

fun SysBaseIfc.Companion.build_atsys_demo_jvm(): SysBaseIfc {
    /*

     */
    val sb = object : SysBaseIfc {
        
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
        }

        override fun log_error(s: Any) {
            dkn_log_error(s)
        }
    }

    return sb
}