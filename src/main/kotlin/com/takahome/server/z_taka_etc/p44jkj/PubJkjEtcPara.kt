@file:Suppress("UNCHECKED_CAST")

package com.takahome.server.z_taka_etc.p44jkj

import com.dkn.common.acommon.interleaveByIndex
import com.dkn.common.acommon.size_1MB
import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.dkn.jvm.bcommon.toEpochMillis
import com.dkn.jvm.ccommon.etc.IShuffle
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.download.VFileItem
import com.dkn.z_taka_etc.p42etc.parse_ffbkOLD
import com.takahome.server.p30service.bookmark.FirefoxBookmarkParserParaIfc
import com.takahome.server.p33download.user_data.bookmark.FFBKData
import java.io.File
import java.time.Duration
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.min

interface IPubJkjMediaPara {
    /**
     * 比如 stepbystep
     * 比如 zac zqd等等
     * 似乎很像firstkey？
     * 这个会记录到日志sug文件中。所以不可随便更换。
     */
    val media_id: String

    val today_title: String

    val jkj_tdir: File

    val jkj_first_key: String get() = media_id

    //    记录启动时刻TA
    val jkj_start_ms: Long

    val info_records: ArrayList<String>

    fun append_info_record(s: String) {
        info_records.add("${AT3.dt_datetime_str_logger("ms")} $s")
    }

    /*

        IJkjServiceV11.Companion.jkj_cat_chan_map_v11.keys// listOf(Cat_esl, Cat_news, Cat_politics人文政经, Cat_etc)
            .associate { cat ->
                val cha_ids = IJkjServiceV11.Companion.jkj_cat_chan_map_v11[cat]!!.map { it.id_uc }.toSet()


     */
    val cats_meta: Map<String, Set<YtbChannelInfo>>

    val jkj_MaxSingleFileSize: Long get() = size_1MB * 200

    val jkj_span_upload: Duration get() = Duration.ofDays(100)

    val jkj_minDurMinutes: Long get() = 3

    val dir_first_level: String get() = "${today_title}_${jkj_first_key}"
}


interface IPubJkjEtcPara : IPubJkjMediaPara {


    fun fetch_ffbk_text(): String

    companion object {

    }

}


class GrpItem(
    val vfi: VFileItem,

    val yvid: String,
    val channel: YtbChannelInfo,
    val uploadtime: Long,
    //单位秒
    val duration: Long,
) {


}

fun f_jkj_group_join(
    items: List<GrpItem>,
    //单位秒
    min_duration_secs: Int,
    max_duration_secs: Int,

    ): List<GrpItem> {
    /*
    完成dur在范围内的过滤
    然后随机抽样出子集，给出一个确定性的序列。
     */

    assert(min_duration_secs in 1..<max_duration_secs)

    data class DE(val start: Int, val exEnd: Int)

    class IEle(
        override val keyStr: String,
        override val r: Double,
        val obj: GrpItem,
    ) : IShuffle

    val DES = listOf(
        DE(-1, 3),
        DE(3, 10),
        DE(10, 30),
        DE(30, 300),
        DE(300, Int.MAX_VALUE),
    )


    val today_zero = LocalDate.now().atStartOfDay().toEpochMillis()
    val day_millis = Duration.ofDays(1).toMillis()

    val ffbk_data: FFBKData = parse_ffbkOLD(object : FirefoxBookmarkParserParaIfc {
        override val firefoxBookmarkFile: File? =null// app_ctx.app_read_ffbk_json(app_ctx.userdata_service)
    })

    fun check_ds(utime: Long, de: DE): Boolean {
        return (today_zero - utime) in (de.start * day_millis until de.exEnd * day_millis)
    }

    fun GrpItem.getds(): DE {
        return DES.first { de -> check_ds(this.uploadtime, de) }
    }

    val items = items.filter { it.duration in (min_duration_secs..max_duration_secs) }

    val itgrp: Map<Pair<String, DE>, List<GrpItem>> = items.groupBy { Pair(it.channel.id, it.getds()) }

    var itm: Map<DE, List<GrpItem>> = itgrp.entries.map { (k, v: List<GrpItem>) ->
        assert(v.isNotEmpty())
        /*
        改成有权重的随机抽样
         */
        val ess = IShuffle.shuffle_weighted_zqd(
            v.map { gitem: GrpItem ->
                // 计算这个权重
                val r = f_vfi_weight_simple_a(ffbk_data, gitem.vfi)
                IEle(keyStr = gitem.yvid, r = r, obj = gitem)
            }
        ) as List<IEle>

        k to ess.first().obj
    }.groupBy({ it.first.second }, { it.second })


    itm = itm.entries.associate { (k, v: List<GrpItem>) ->

        val ess = IShuffle.shuffle_weighted_zqd(
            v.map { gitem: GrpItem ->
                // 计算这个权重
                val r = f_vfi_weight_simple_a(ffbk_data, gitem.vfi)
                IEle(keyStr = gitem.yvid, r = r, obj = gitem)
            }
        ) as List<IEle>

        k to (ess.map { it.obj })
    }

    fun f_iter(): Sequence<GrpItem> {
        val itls = DES.map { itm[it] ?: listOf() }
            .map { it.iterator() }
            .toList()
//        val itls = listOf(n3, n10, n30, n300).map { it.iterator() }.toList()
        return interleaveByIndex(*itls.toTypedArray())
    }

    return f_iter().toList()
}


fun f_jkj_根据时间进行选择(vfss: List<VFileItem>, cat: String, para: IJkjParaV11): List<VFileItem> {
    val _all_dur = AtomicLong(0)
    val _channel_cnt = mutableMapOf<String, Int>()
    fun f_increase_cnt(cha_id: String) {
        val c = _channel_cnt.getOrDefault(cha_id, defaultValue = 0)
        _channel_cnt[cha_id] = c + 1
    }

    fun f_can_take_more(cha_id: String): Boolean {
        return cha_id !in _channel_cnt
                || _channel_cnt[cha_id]!! < para.jkj_force_每个频道每天最多推荐个数(
            cha_id
        )
    }

    val vfis: List<VFileItem> = vfss.mapNotNull { vfi: VFileItem ->
        val cat_limit_secs = para.lmt_cat_dur_minutes(cat) * 60
        val channel_id = vfi.tmp_info!!.channel_id!!
        val dur_original = vfi.tmp_info!!.duration
        val cratio = para.jkj_channel_倍速(channel_id)
            .coerceAtLeast(1.0)
            .coerceAtMost(2.0)
        val dur_really_occupied = (dur_original / cratio).toLong()

        val minlmt_secs = 30

        when {

            _all_dur.get() >= cat_limit_secs -> return@mapNotNull null

            dur_really_occupied < minlmt_secs -> return@mapNotNull null

            _all_dur.get() + dur_really_occupied < cat_limit_secs && f_can_take_more(channel_id) -> {
                _all_dur.getAndAdd(dur_really_occupied)// dur_real
                vfi.tmp_jkj_dur_original = dur_original
                vfi.tmp_jkj_dur_clip = dur_original
                vfi.tmp_jkj_ratio = cratio
                f_increase_cnt(channel_id)
                return@mapNotNull vfi
            }

            _all_dur.get() + dur_really_occupied >= cat_limit_secs && f_can_take_more(channel_id) -> {
                val dur_real2 = min((cat_limit_secs + 60 * 3) - _all_dur.get(), dur_really_occupied)

                when {
                    dur_real2 < minlmt_secs -> return@mapNotNull null

                    /*
                    此处不应该再根据 总时长占比进行判断。无论长短 都应该选择。
                     */
                    true || dur_real2.toDouble() / dur_really_occupied >= 1.0 / 5 -> {
                        _all_dur.getAndAdd(dur_real2)
                        vfi.tmp_jkj_dur_original = dur_original
                        //后续处理是首先trim截取 然后调整倍率。
                        vfi.tmp_jkj_dur_clip = (dur_real2 * cratio).toLong()
                        vfi.tmp_jkj_ratio = cratio
                        f_increase_cnt(channel_id)
                        return@mapNotNull vfi
                    }

                    else -> return@mapNotNull null
                }

            }

            else -> return@mapNotNull null

        }


    }.toList()

    return vfis

}

fun f_vfi_weight_simple_a(ffbk_data: FFBKData, vfi: VFileItem): Double {
    /*
    如果在 ffbk中
    L5 -> 50
    L4 -- 40
    L3 -- 30
    L2 -- 20
    */
    val yvid = vfi.ytbid
    val base = 10.0
    val pr = 1.5
    fun f_ratio(p: Double) = base * Math.pow(pr, p)
    val r = when {
        yvid in ffbk_data.L2yidset -> f_ratio(0.0)
        yvid in ffbk_data.L3yidset -> f_ratio(1.0)
        yvid in ffbk_data.L4yidset -> f_ratio(2.0)
        yvid in ffbk_data.L5yidset -> f_ratio(3.0)
        else -> 1.0
    }
    return r

}