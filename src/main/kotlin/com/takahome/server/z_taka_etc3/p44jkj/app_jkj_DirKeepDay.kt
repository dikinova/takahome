package com.takahome.server.z_taka_etc3.p44jkj

import com.dkn.common.acommon.size_1MB
import com.dkn.dkmp.ytb.Cat_esl
import com.dkn.dkmp.ytb.Cat_news
import com.dkn.dkmp.ytb.Cat_news新闻
import com.dkn.dkmp.ytb.Cat_politics人文政经
import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.formatter_date_yyyyMMdd
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.ccommon.learn.RandomExample
import com.dkn.z_taka_etc1.p42etc.book.IDkBkgroupMedia
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder
import com.dkn.z_taka_etc1.p42etc.book.RandomNormalDisCfg
import com.dkn.z_taka_etc1.p42etc.old.chalib_2025
import com.dkn.z_taka_etc1.p42etc.old.path_mnt_q
import com.takahome.server.p33download.appPara
import java.io.File
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

//
val app_jkj_DirKeepDay: Int by lazy {
    appPara._i_jkj目录保存天数
//    if (app_is_prod) 5 else 3
}
val app_jkj_DirTmpDay: Int by lazy {
    if (app_is_prod) 20 else 5
}

val jkj_writer_threads转码时并发线程数量: Int by lazy {
    if (app_is_prod) 4 else 3
}
val IJkjServiceV11.Companion.jkj_SBS_cat_limit_minutes: Map<String, Int> by lazy {
    //设置时间的百分比
    val m_base = mapOf(
        Cat_esl to 25,
        Cat_news to 25,
//        Cat_etc to 20,
        Cat_politics人文政经 to 30,
        Cat_news新闻 to 20,
    )
    assert(m_base.values.sum() == 100) { "err95305" }
    val book_dur = 15 + 10 + 10
    val total = 80 - book_dur //分钟数
    val m_prod = m_base.entries.associate { (k, v) -> Pair(k, (v / 100.0 * total * 0.9).toInt()) }
    var m_dev: Map<String, Int>
    if (false)
        m_dev = m_prod.entries.associate { (k, v) -> Pair(k, v / 5) }
    m_dev = m_prod
    when {
        app_is_prod -> m_prod
        else -> m_dev
    }
}

val IJkjServiceV11.Companion.jkj_SBS_cat_chan_map_v11: Map<String, Set<YtbChannelInfo>> by lazy {
    mapOf(
        Cat_esl to chalib_2025.chaids_202509_esl.values.toSet(),
        Cat_news to
                (chalib_2025.chaids_202509_news.values.toSet() +
                        chalib_2025.chaids_202509_etc.values.toSet()),
//        Cat_etc to ,
        Cat_politics人文政经 to chalib_2025.chaids_202509_人文政治.values.toSet(),
        Cat_news新闻 to chalib_2025.chaids_202509_新闻.values.toSet(),
    )
}


interface IJkjServiceV11 {


    companion object {

    }

}


interface IJkjParaV11 : IPubJkjMediaPara, IJkjServiceV11 {

    override val jkj_MaxSingleFileSize: Long get() = size_1MB * 200

    override val jkj_span_upload: Duration get() = Duration.ofDays(300)

    //    val jkj_MaxDurMinutes: Int get() = 30//最长是50分钟
    // 时间单位是分钟。限制进入jkj的视频的最短时间长度。
    override val jkj_minDurMinutes: Long get() = 2

    val v精读_bookgrp_media: IDkBkgroupMedia
    val v泛读_bookgrp_media_a: IDkBkgroupMedia? get() = null
    val v泛读_bookgrp_media_b: IDkBkgroupMedia? get() = null

    fun bk_medias() =
        listOfNotNull(v精读_bookgrp_media, v泛读_bookgrp_media_a, v泛读_bookgrp_media_b)

    val music_book: IDkSingleBookBuilder get() = IDkSingleBookBuilder.dkbm_music2025

    fun jkj_force_每个频道每天最多推荐个数(cid: String) = 1


    /*
    listOf(Cat_esl, Cat_news, Cat_etc)
     */
    val english_cats: List<String>

    /*
    listOf(Cat_news新闻, Cat_politics人文政经)
     */
    val chinese_cats: List<String>


    fun jkj_channel_倍速(channel_id: String): Double {
        /*
        之所以倍速是一个范围，是可以将语速呈现出多样化，不要太枯燥单一了。
         */

        val r = when {
            channel_id in chalib_2025.chaids_202509_esl ->
                RandomNormalDisCfg(
                    mean = 1.2,
                    sigma = 0.15,
                    trim_min = 1.0,
                    trim_max = 1.7
                )

            channel_id in chalib_2025.chaids_202509_news ->
                RandomNormalDisCfg(
                    mean = 1.4,
                    sigma = 0.2,
                    trim_min = 1.1,
                    trim_max = 1.7
                )

            channel_id in chalib_2025.chaids_202509_etc ->
                RandomNormalDisCfg(
                    mean = 1.5,
                    sigma = 0.2,
                    trim_min = 1.1,
                    trim_max = 1.99
                )

            channel_id in chalib_2025.chaids_202509_人文政治 ->
                RandomNormalDisCfg(
                    mean = 1.7,
                    sigma = 0.15,
                    trim_min = 1.4,
                    trim_max = 1.99
                )

            channel_id in chalib_2025.chaids_202509_新闻 ->
                RandomNormalDisCfg(
                    mean = 1.7,
                    sigma = 0.15,
                    trim_min = 1.4,
                    trim_max = 1.99
                )

            else -> RandomNormalDisCfg(
                mean = 1.2,
                sigma = 0.15,
                trim_min = 1.0,
                trim_max = 1.7
            )
        }.let { RandomExample.random_double(it) }

        assert(r in 1.0..2.0) { "err87353" }

        return r
    }

    /*
            return IJkjServiceV11.jkj_stepbystep_cat_limit_minutes[cat]!!

     */
    fun lmt_cat_dur_minutes(cat: String): Int


    companion object {
        val JKJ_publish_stepbystep_media_id = "StepByStep".lowercase()

        val JKJ_publish_zqd_media_id = "Zqd".lowercase()


    }

}

val app_jkj_rsync_to_phuser: File by lazy {

    when {
        app_is_prod -> {
            val s = "${path_mnt_q}/users/ph_users/ph_users/zqd/YT_EVERYDAY"
            File(s)
        }

        else -> {
            val s = "${path_mnt_q}/users/ph_users/ph_users/zqd/YT_SBS_dev"
            File(s).makedirsIfNotExist()
        }
    }


}


val app_jkj_start_hour_of_day: Int? by lazy {
    12 + 4
}

fun app_daystr_get_jkj_affective_day(): String {
    /*
    原来的设计是系统当前的自然日的时间。
    后来发现这个设计可以改善。这种设计的问题之一 是零点会产生新的数值，从而激发jkj数据生成，而这个时间其实最好是用来下载数据。
    希望将时间调整到 晚上8点左右。后来改变为晚上7点左右。

     */
    val today = LocalDate.now()
    val tomorrow = LocalDate.now().plusDays(1)
    val nowhour = LocalDateTime.now().hour
    val rd = if (nowhour >= app_jkj_start_hour_of_day!!) tomorrow else today
    return rd.format(formatter_date_yyyyMMdd)
}


fun IJKJWritePara.Companion.f_V11_video_report_file(
    target_dir: File,
    dir_first_level: String,
    day_str: String,
    media_id: String,

    ): File {

    val etcdir = File(target_dir, "$dir_first_level/${day_str}_${media_id}_etc")
        .makedirsIfNotExist()
    val fname = "$dir_first_level-report.txt"
    val f = File(etcdir, fname)
    return f
}