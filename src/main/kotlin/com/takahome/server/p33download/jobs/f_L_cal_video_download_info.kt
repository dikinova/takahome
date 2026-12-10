@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.jobs

import com.dkn.common.acommon.log_debug
import com.dkn.jvm.bcommon.appIsProd
import com.dkn.jvm.bcommon.f_最近N天估算epochms数值
//import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.minutes

fun f_L_cal_video_download_info(
    hourHis: MutableList<VHourSnap>,
    dayHis: MutableList<VDayStatus>,
    scheduler_single: ScheduledExecutorService
) {
     run {
        /*
        在recordcnt中 统计当日成功下载的数量 字节总量
        要统计并打印最近10日的下载量 videook, videoerr。之前的去掉，以免数据太多太杂。

        v1131_DownVideoOk,
        v1132_DownVideoErr,
        v1133_DownVideoBytes,

        每个小时统计一次增量。
        记录 当前时刻 key，增量值
        并刷新生成统计结果。

        在 log/report文件中体现。

         */
        val DaysN = 10
        val job_span = if (appIsProd) 60.minutes else 3.minutes
        fun f_统计视频下载增量() {
            DownVideoKeys.forEach { k ->
                hourHis.add(
                    VHourSnap(
                        ms = AT3.fepochMS(),
                        key = k.toString(),
                        v = AT2.recordCnt(k, inc = 0).cnt.load()
                    )
                )
            }

            val v最近N天的日期数据: List<Triple<String, Long, Long>> by lazy {
                f_最近N天估算epochms数值(1)
                //按照时间升序排列。 title=20251010,start=2342342 epoch-ms,end=234324324 epoch-ms
            }

            assert(v最近N天的日期数据.size == 1)
            val (today, todaystart, todayend) = v最近N天的日期数据.last()

            DownVideoKeys.forEach { rk ->
                /*
                找到当日的数据。
                如果没有，则创建。
                 */
                val hourHisOfKey: List<VHourSnap> = hourHis.filter { it.key == rk.toString() }
                val v今日之前最后一个数据 = hourHisOfKey.lastOrNull { it.ms < todaystart }
                val v今日最后数据 = hourHisOfKey.lastOrNull { it.ms >= todaystart }

                //移除今日统计 重新对今日进行统计
                dayHis.filter { it.daystr == today && it.key == rk.toString() }
                    .also { assert(it.size <= 1) { "err56588 size:${it.size}" } }
                    .forEach { dayHis.remove(it) }

                val oldv = v今日之前最后一个数据?.v ?: 0L
                val newv = v今日最后数据?.v ?: oldv
                val delta = newv - oldv

                dayHis.add(VDayStatus(daystr = today, key = rk.toString(), v = delta))
                log_debug("step88510 add dayHis ${dayHis.last().to_simplestr()}")
            }

            run {
                //确保数据不会太多。
                val jh = job_span.inWholeMinutes.toDouble() / 60
                val hourHisLmt = (DaysN * 1.2 * 24 / jh * DownVideoKeys.size).toInt()
                while (hourHis.size > hourHisLmt) {
                    hourHis.removeFirst()
                }
                while (dayHis.size > (DaysN * 1.2 * DownVideoKeys.size).toInt()) {
                    dayHis.removeFirst()
                }
            }
        }
        scheduler_single.scheduleWithFixedDelay(
            catchAllRunnable { f_统计视频下载增量() },
            0, job_span.inSeconds, TimeUnit.SECONDS
        )
    }
}