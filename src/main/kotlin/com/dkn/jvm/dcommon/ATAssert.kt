@file:Suppress("FunctionName")

package com.dkn.jvm.dcommon

import com.dkn.jvm.dcommon.AT2.Companion.log_error

fun ATAssert(c: Boolean, logErr: Boolean = true, msg: (() -> Any)? = null) {
    if (!c) {
        //这里面不能使用本assert函数。否则形成循环调用。
        // cb和 log_error函数中均不能使用assert_函数
        val _msg: String = msg?.invoke()?.toString() ?: "MYUNKNOWN ERROR 11"// s()
        if (logErr) {
            log_error(_msg)
        }
        throw MyAstException(_msg)
    }

}

fun createATassert(logErr: Boolean): (Boolean, (() -> Any)?) -> Unit {
    return { c, msg ->
        ATAssert(c, logErr, msg)
    }
}

