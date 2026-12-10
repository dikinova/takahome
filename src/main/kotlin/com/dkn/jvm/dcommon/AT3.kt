@file:Suppress("ConstPropertyName")

package com.dkn.jvm.dcommon

import com.dkn.common.acommon.ytb.ATIfc
import com.dkn.jvm.dcommon.AT2.Companion.RecordLogError
import kotlinx.coroutines.CoroutineScope
import java.io.File
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.uuid.ExperimentalUuidApi


class AT3 : ATIfc {

    companion object {

        private val at3 = AT3()

        const val ProfileProd = "prod"
        const val ProfileDev = "dev"
        const val ProfileTest = "p95test"

        var _app_profile: String = ""

        val app_profile get() = _app_profile

        fun never(s: Any? = null): Nothing {
            val msg = "err32363 never come here " + (s?.toString() ?: "")
            AT2.log_error(msg)
            AT2.recordCnt(RecordLogError, msg = msg)
            throw RuntimeException(msg)
        }

        fun fail(a: Any? = null): Nothing = at3.fail(a)


        fun do_nothing() = at3.do_nothing()

        fun unimplemented(s: Any? = null): Nothing = at3.unimplemented()


        fun unsupported(a: Any? = null): Nothing = at3.unsupported(a)

        fun deprecated(a: Any? = null): Nothing = at3.deprecated(a)

        fun throwe(s: Any): Nothing = at3.throwe(s)

        @OptIn(ExperimentalUuidApi::class)
        fun uuid_str(): String = at3.uuid_str()

        class _MyExp() : java.lang.RuntimeException()

        fun assure_assert_enabled_jvm() {
            try {
                assert(false) { "bad" }
                throw _MyExp()

            } catch (e: AssertionError) {
                //ok
                return
            } catch (e: _MyExp) {
                //bad
                throw RuntimeException("assert not enabled")
            }

        }

        fun check_assert_enabled_jvm(): Boolean {
            try {
                assert(false) { "bad" }
                throw _MyExp()

            } catch (e: AssertionError) {
                //ok
                return true
            } catch (e: _MyExp) {
                //bad
                return false
            }

        }


        val isLinux get() = OSUtils.isLinux
        val isWindows get() = OSUtils.isWindows


        fun fepochMS(): Long {
            return System.currentTimeMillis()
        }

        fun fepochSecs_double(): Double {
            return (fepochMS() / 1000.0)//.toFloat()
        }

        val dt_str_simple_a get() = dt_datetime_str_logger()

        fun dt_datetime_str_logger(
            precision: String = "s",
            noColon: Boolean = false,
        ): String {
            /*

        dts = dt.strftime(AT.STRFMT_ISO_ALL_A)

        if precision == "a":
            pass
        elif precision == "ms":
            dts = dts[: (10 + 1 + 8 + 4)]
        elif precision == "s":
            dts = dts[: (10 + 1 + 8)]
        elif precision == "d":
            dts = dts[:(10)]
        else:
            AT.never()

        if noColon:
            # 以前是替换为-符号 后来为了直观 改成 2020-01-02T01H23m34 这样的形式
            dts = dts.replace(":", "H", 1)
            dts = dts.replace(":", "m", 1)

        return dts

             */

            assert(precision in ("a,ms,s,d".split(",")))
            var dts = epoch_mills_to_str()
            dts = when (precision) {
                "a" -> dts
                "ms" -> dts.take(10 + 1 + 8 + 4)
                "s" -> dts.take(10 + 1 + 8)
                "d" -> dts.take(10)
                else -> never()
            }

            if (noColon) {
                dts = dts.replaceFirst(":", "H")
                    .replaceFirst(":", "m")
//                    .replaceFirst("-","Y")
//                    .replaceFirst("-","M")
            }

            return dts
        }


        //------------------------------------------

        val app_start_time_str = dt_datetime_str_logger()


        lateinit var _tmp_dir: File //= File("tmp")


        lateinit var corIoScope: CoroutineScope


    }
}

fun epoch_mills_to_str(
    em: Long? = null,
    formatter: DateTimeFormatter = DateTimeFormatter.ISO_DATE_TIME,
): String {
    /*
    将 epoch毫秒值 转换为 时间字符串。
    缺省格式为
    2025-10-16T03:44:23.465

     */
    val epochMilliseconds = em ?: AT3.fepochMS()


    // 方法1: 使用 Instant 和 ZoneId
    val instant = Instant.ofEpochMilli(epochMilliseconds)
    val localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())


    // 转换为字符串
//    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
//    val formatter = DateTimeFormatter.ISO_DATE_TIME
    val formattedDateTime = localDateTime.format(formatter)
    return formattedDateTime
}




