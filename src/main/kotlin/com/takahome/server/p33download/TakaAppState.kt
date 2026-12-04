package com.takahome.server.p33download

import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi

//import java.util.concurrent.atomic.AtomicLong

/*

为什么使用java atomic?


为什么使用kt atomic？


 */

//@Serializable AtomicLong在kt中不能缺省的序列化。
class TakaAppState @OptIn(ExperimentalAtomicApi::class) constructor(
    val web_hit_before: AtomicLong = AtomicLong(0),
    val web_hit_after: AtomicLong = AtomicLong(0),
    val web_hit_except: AtomicLong = AtomicLong(0),
    val meili_video_cnt: AtomicLong = AtomicLong(-1),
    val meili_plist_cnt: AtomicLong = AtomicLong(-1),
    val solr_videos_cnt: AtomicLong = AtomicLong(-1),
    @Volatile
    var ytdlp_latest_version: String = "",
    @Volatile
    var ytdlp_run_version: String = "",
    @Volatile
    var ytdlp_video_history: List<String> = emptyList(),


) {
    companion object {

    }
}