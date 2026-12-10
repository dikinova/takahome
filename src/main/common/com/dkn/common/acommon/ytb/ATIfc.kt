package com.dkn.common.acommon.ytb

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface ATIfc {

    fun fail(a: Any? = null): Nothing {
        throw Exception("${a ?: ""} [err10499 failure]")
    }

    fun do_nothing() {
        //
    }

    fun never(a: Any? = null): Nothing {
        throw Exception("${a ?: ""} [err57265 never]")
    }

    fun unimplemented(a: Any? = null): Nothing {
        throw RuntimeException("unimplemented err59482 $a")
    }


    fun unsupported(a: Any? = null): Nothing {
        throw RuntimeException("unsupported96253 $a")
    }

    fun deprecated(a: Any? = null): Nothing {
        throw RuntimeException("deprecated41870 $a")
    }

    fun throwe(s: Any): Nothing {
        throw RuntimeException(s.toString())
    }

    @OptIn(ExperimentalUuidApi::class)
    fun uuid_str(): String {
//            小写 32个字符
        val r = Uuid.random().toHexString()
        return r
    }


    companion object {
        val curr = object : ATIfc {}
    }


}