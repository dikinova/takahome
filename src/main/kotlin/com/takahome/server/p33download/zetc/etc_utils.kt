package com.takahome.server.p33download.zetc

import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.sleep_milliseconds
import com.dkn.jvm.bcommon.toEpochMillis
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p33download.AppContext
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.user_data.zxxx.app_read_ffbk_json
import com.takahome.server.z_taka_etc.p44jkj.*
import java.io.File
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicLong


val app_jkj_start_hour_of_day2 get() = app_jkj_start_hour_of_day

//fun app_jkj_target_dir2() = app_jkj_target_dir()

private val _last_check_across = AtomicLong(0)


fun AppContext.check_across_specified_hour(hour: Int): Boolean = synchronized(this) {

    val last = _last_check_across.get()
    _last_check_across.set(AT3.fepochMS())

    val target = LocalDate.now().atStartOfDay().withHour(hour)// LocalDateTime.now().withHour(hour)
    if (last > 0 && target.toEpochMillis() in last.._last_check_across.get()) {
        return true
    } else {
        return false
    }

}

fun app_daystr_get_jkj_affective_day2() = app_daystr_get_jkj_affective_day()


fun f_run_jkj_copy(today_title_jkj: String) {
    AT2.recordCnt(TakaServerLogEvent.v3117_NasJKJCopyStart).log_info()
    logDownPhrase("极空间拷贝") {
        if (true) {
            app_main_run_jkj_stepbystep(today_title_jkj)
        }

        if (true) {
            app_main_run_jkj_zac(today_title_jkj)
        }

        if (true) {

            AT2.recordCnt(TakaServerLogEvent.v3119_JkjZqdsCopyStart).log_info()

            val jkjpara = object : IPubJkjEtcPara {
                override val media_id: String = IJkjParaV11.Companion.JKJ_publish_zqd_media_id
                override val today_title: String = today_title_jkj
                override val jkj_tdir: File = File(
                    app_jkj_target_dir(),
                    "${today_title_jkj}_${IJkjParaV11.Companion.JKJ_publish_stepbystep_media_id}"
                )
                override val jkj_start_ms: Long = AT3.fepochMS()
                override val info_records: ArrayList<String> = ArrayList()

                override val cats_meta: Map<String, Set<YtbChannelInfo>> =
                    IJkjServiceV11.jkj_SBS_cat_chan_map_v11

                override fun fetch_ffbk_text(): String {
                    return appCtx.app_read_ffbk_json(appCtx.userdata_service)
                }
            }
            demo_05_JKJ规则202509a_Zqd拷贝数据到局域网JKJ存储目录(jkjpara)

            f_sync_stepbystep_to_DiskP_phuser()

        }

    }

    if (false) {
        /*
                不再需要等待。不用担心占用上一天的下载额度。
                频道搜索下载直接指定了固定的下载额度。
                 */
        log2_info("step22977 waiting two dates equale")
        if (app_is_prod && false) {
            fun wait_两个日期重合() {
                while (true) {
                    if (daystr_get_current_day() == app_daystr_get_jkj_affective_day()) {
                        break
                    }
                    sleep_milliseconds(1000 * 60)
                }
            }
            //这样做是防止这个下载提前启动 占用了上一天的下载额度。
            wait_两个日期重合()
        }
        log2_info("step70804 waiting end")
    }
}

fun f_check_jkj_stepbystep(today_title_jkj: String): Boolean = IJKJWritePara.f_V11_video_report_file(
    app_jkj_target_dir(),
    "${today_title_jkj}_${IJkjParaV11.JKJ_publish_stepbystep_media_id}",
    day_str = today_title_jkj,
    media_id = IJkjParaV11.JKJ_publish_stepbystep_media_id,
).exists().not()




