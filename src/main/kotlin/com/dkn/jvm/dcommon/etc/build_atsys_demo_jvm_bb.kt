package com.dkn.jvm.dcommon.etc

import com.dkn.common.acommon.*
import com.dkn.jvm.dcommon.AT3

fun build_atsys_demo_jvm_bb(_to_println: Boolean = false): SysBaseIfc {
    val at = object : SysBaseIfc {

        private fun f_to_println(s: Any) {
            if (_to_println) {
                println("step39332 $s")
            }
        }

        override val log_to_println: Boolean
            get() = _to_println


        override fun log_trace(s: Any) {
            f_to_println(s)
            dkn_log_trace(s)
        }


        override fun log_debug(s: Any) {
            f_to_println(s)
            dkn_log_debug(s)
        }

        override fun log_info(s: Any) {
            f_to_println(s)
            dkn_log_info(s)
        }

        override fun log_warn(s: Any) {
            f_to_println(s)
            dkn_log_warn(s)

        }

        override fun log_error(s: Any) {
            f_to_println(s)
            dkn_log_error(s)

        }

        override fun fepochMS(): Long {
            return AT3.fepochMS()
        }


    }

    return at
}