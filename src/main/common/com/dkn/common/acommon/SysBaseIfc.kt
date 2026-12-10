package com.dkn.common.acommon

import io.github.oshai.kotlinlogging.KLogger
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


interface SysBaseIfc {

    val version: String get() = "0.01"
    fun fepochMS(): Long

    fun println_(s: Any) {
        println("${log_to_println} $s")
    }


    val logger: KLogger get() = loggerKmp


    val log_to_println get() = false

    fun log_trace(s: Any)


    fun log_debug(s: Any)


    fun log_info(s: Any)

    fun log_warn(s: Any)

    fun log_error(s: Any)


    fun never(s: Any? = null): Nothing {
        val msg = "err29941 never come here " + (s?.toString() ?: "")
//        AT2.log_error(msg)
//        AT2.record_cnt(RecordLogError, msg = msg)
        throw Exception(msg)
    }

    fun fail(msg: Any? = null): Nothing {
        val msg = "${msg ?: ""} [err82610 fail error]"
        log_error(msg)
        throw Exception(msg)
    }


    fun do_nothing() {
        //
    }

    fun unimplemented(): Nothing {
        throw Exception("unimplemented")
    }

    fun getCurrentTimeMillis(): Long {
        return fepochMS()
//        return kotlin.system.getTimeMillis()

//                return kotlin.time.Clock.System.now().toEpochMilliseconds()
    }

//    fun fepochMS(): Long {
//        return getCurrentTimeMillis()
//    }

    fun fepochSecs_double(): Double {
        return (fepochMS() / 1000.0)//.toFloat()
    }

    @OptIn(ExperimentalUuidApi::class)
    fun uuid_str(): String {
//            小写 32个字符
        val r = Uuid.random().toHexString()
        return r
    }


    companion object {
        lateinit var curr: SysBaseIfc

    }


}


inline val AtSys get() = SysBaseIfc.curr
inline val AtLogger get() = AtSys.logger

inline val AtSys_now_ms get() = AtSys.fepochMS()


fun log_trace(s: Any) = AtSys.log_trace(s)
fun log_debug(s: Any) = AtSys.log_debug(s)
fun log_info(s: Any) = AtSys.log_info(s)
fun log_warn(s: Any) = AtSys.log_warn(s)
fun log_error(s: Any) = AtSys.log_error(s)


