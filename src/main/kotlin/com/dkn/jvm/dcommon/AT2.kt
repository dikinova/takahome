@file:Suppress("IfThenToElvis")
@file:OptIn(ExperimentalAtomicApi::class)

package com.dkn.jvm.dcommon

import com.dkn.common.acommon.AtSys
import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.RecordLogItem
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2.Companion.recordInfoStr
import org.slf4j.spi.LoggingEventBuilder
import java.io.InputStream
import java.time.LocalDate
import java.util.*
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.fetchAndIncrement
import kotlin.concurrent.thread
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit


open class AT2 {

    companion object {

        var LogTag = "dkn"

        const val RecordLogWarn = "RecordLogWarn"
        const val RecordLogError = "RecordLogError"

        private val cnt_map = TreeMap<String, RecordLogItem>()
        private val datekey_map = HashMap<DateKey, RecordLogItem>()


        private val _log_id = AtomicLong(10000)
        private fun log_id(): Long = _log_id.fetchAndIncrement()

        fun assert_(c: Boolean, msgcb: (() -> Any)? = null) {
// = { "MYUNKNOWN ERROR" }
            if (!c) {
                //这里面不能使用本assert函数。否则形成循环调用。
                // cb和 log_error函数中均不能使用assert_函数
                val msg: String = msgcb?.invoke()?.toString() ?: "MYUNKNOWN ERROR 42"// s()
                log_error(msg)
                throw MyAstException(msg)
            }

        }

        fun assert_(msg: String?, cb: (() -> Boolean)) {
            if (!cb()) {
                //这里面不能使用本assert函数。否则形成循环调用。
                // cb和 log_error函数中均不能使用assert_函数
                val msg: String = cb?.toString() ?: "MYUNKNOWN ERROR 53"// s()
                log_error(msg)
                throw MyAstException(msg)
            }

        }


        var _last_click = 0.0
        fun remove_quick_click(interval: Double = 1.0, job: () -> Unit) {
            val now = AT3.fepochSecs_double()
            if (now - _last_click >= interval) {
                _last_click = now
                job()
            } else {
                AT3.do_nothing()
            }
        }


        fun log_warn(s: Any, record: Boolean = true) {
            val msg = "[${log_id()}] $s"
            if (record) {
                recordCnt(RecordLogWarn, msg = msg)
            }
//            Log.w(LogTag, msg)
            AtSys.log_warn(msg)

            val msgs = _warn_msgs
            msgs.add(msg)
            if (msgs.size > 10) {
                msgs.removeAt(0)
            }

        }

        val logger get() = appLogger

        val _warn_msgs = ArrayList<String>()
        val _error_msgs = ArrayList<String>()

        fun log_error(s: Any, record: Boolean = true) {
            val dt = AT3.dt_datetime_str_logger()
            val msg = "[${log_id()} $dt] $s"
            if (record) {
                recordCnt(RecordLogError, msg = msg)
            }
            AtSys.log_error(msg)

            val msgs = _error_msgs
            msgs.add(msg)
            if (msgs.size > 10) {
                msgs.removeAt(0)
            }
        }

        fun record_clear(key: Any) {
            synchronized(this) {
                cnt_map.remove(key)
            }
        }

        fun record_reset(
            key: Any,
            v: Int? = null,
            t: Boolean = false,
            msg: String? = null
        ): RecordLogItem {
            /*
            对于使用这个函数的key 就只能说是简单使用了 内部的date-key就没有意义了。
             */
            val msg = if (!t) msg else "${AT3.dt_str_simple_a} ${msg ?: ""}".trim()
            synchronized(this) {
                val it = recordCnt(key, inc = null)
                it.cnt.store(v?.toLong() ?: 0L)
                it.msg = msg
                if (msg != null) {
                    it.add_last_msgs(msg)
                }
                return it
            }
        }

        fun recordGetValue(key: Any, date: LocalDate? = null): Long {
            val kstr = key.toString().trim()
            assert(kstr.isNotEmpty()) { "err22359 bad empty key" }

            synchronized(this) {

                when {
                    date == null -> {
                        val c: RecordLogItem = cnt_map.getOrPut(kstr) {
                            RecordLogItem(key = kstr, cnt = AtomicLong(0))
                        }
                        return c.value
                    }

                    else -> {
                        val dk = DateKey(date, kstr)
                        val dkc: RecordLogItem = datekey_map.getOrPut(dk) {
                            RecordLogItem(key = dk.toString(), cnt = AtomicLong(0))
                        }
                        return dkc.value
                    }
                }


            }

        }

        fun recordCallback(
            keybase: Any,
            msg: String = "",
            rethrow: Boolean = true,
            loge: LoggingEventBuilder? = null,
            spanLowerLmt: Long = 1000L * 5,
            cb: () -> Unit
        ) {

            val loge = loge ?: appLogger.atDebug()
            val startMs = AtSys_now_ms
            fun fmsg(endMs: Long?): String {
                val dur: String = when {
                    endMs == null -> ""
                    endMs - startMs < spanLowerLmt -> ""
                    else -> ((endMs - startMs) / 1000).seconds.let { "[$it]" }
                }
                return "${AT3.dt_str_simple_a} $dur $msg".trim()
            }

            try {

                var item = recordCnt(key = "${keybase}_Begin", msg = fmsg(endMs = null))
                loge.log(item.toStrSimple())

                cb()

                item = recordCnt(key = "${keybase}_End", msg = fmsg(endMs = AtSys_now_ms))
                loge.log(item.toStrSimple())


            } catch (e: Throwable) {
                val item = recordCnt(key = "${keybase}_Error", msg = fmsg(endMs = AtSys_now_ms))
                loge.log(item.toStrSimple())
//                    ?: AtSys.log_warn(item.toStrSimple())
                appLogger.info(item.toStrSimple())

                if (rethrow) {
                    throw e
                }


            }
        }


        fun recordCnt(
            key: Any,
            inc: Int? = 1,
            t: Boolean = false,
            msg: String? = null
        ): RecordLogItem {
            val addTimestampBeforeMsg = t
            /*
            key的标准结构 xyyyy_tttt
                x是单字符前缀 一般使用v或者V等单个英文字母。
                yyyy是数字编号 数字部分可以1-N个数字。位数没有限制。
                后面是title部分。这部分是辅助阅读的提示词。

            enum class MyLogEvent {
                v1000_JobStart,
                v1004_JobEndOk,
                v1006_JobEndErr,

            如果调用参数inc=null 意味着将这个key从map中去掉 设置为null

             */
            val kstr = key.toString().trim()
            assert(kstr.isNotEmpty()) { "err37559 bad empty key" }

            synchronized(this) {
                val ritem: RecordLogItem = cnt_map.getOrPut(kstr) {
                    RecordLogItem(key = kstr, cnt = AtomicLong(0))
                }

                val dk = DateKey(LocalDate.now(), kstr)
                val dkc: RecordLogItem = datekey_map.getOrPut(dk) {
                    RecordLogItem(key = dk.toString(), cnt = AtomicLong(0))
                }

                when {
                    inc == null -> {
//                        return ritem
                    }

                    else -> {
                        val delta = inc.toLong()
                        ritem.cnt.addAndFetch(delta)
                        val msg = when {
                            !addTimestampBeforeMsg -> msg
                            else -> "${AT3.dt_str_simple_a} ${msg ?: ""}".trim()
                        }
                        ritem.msg = msg
                        if (msg != null) {
                            ritem.add_last_msgs(msg)
                        }

                        dkc.cnt.addAndFetch(delta)

                        // 暂不copy 意义不大
//                        return ritem
                    }
                }

                return ritem


            }

        }

        fun recordInfoStr(): String {
            val msgLMT = 1024
            val r: List<String>
            synchronized(this) {
                r = cnt_map.map { (k, c) ->
                    ("" +
                            "${k} \t" +
                            "${c.cnt.load().WTS_} \t" +
                            (c.msg?.take(msgLMT) ?: "")
                            )
                }
            }
            return r.joinToString(separator = "\n")
        }


        fun read_ins(ins: InputStream, buf: ByteArray, off: Int, len: Int) {
            /*
            从ins中读取len个byte 存储在buf-off中。需要调用者保证buf的空间足够。
            如果ins已经结束等原因而无法完成 抛出异常
            后续 这个函数可能需要优化

             */

            var _off = off
            var _len = len

            if (len == 0) {
                return
            }

            while (true) {
                assert_(_off >= 0 && _len > 0)
                val n = ins.read(buf, _off, _len)
                assert_(n > 0)
                if (n == _len) {
                    break
                } else {
                    _off += n
                    _len -= n
                }
            }

        }
    }


}

data class DateKey(val date: LocalDate, val kstr: String)



fun AT2_record_start_log_thread(
    logeb: LoggingEventBuilder,
    wait_ms: Long? = null,
    prefix: String? = null,
) {
    val wms = wait_ms ?: 3.minutes.toLong(DurationUnit.MILLISECONDS)

    fun job() {
        var _log_cnt = 0
        while (true) {
            Thread.sleep(wms)
            var s = recordInfoStr()
            if (prefix != null) {
                s = s.lineSequence().map { "$prefix $it" }
                    .joinToString("\n")
            }
            logeb.log("step28029 $_log_cnt record cnt: ${"=".repeat(30)} \n$s")
            _log_cnt += 1
        }
    }

    thread(start = true, isDaemon = true) { job() }
}
