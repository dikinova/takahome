package com.takahome.server.p35parser.meili

import com.dkn.common.acommon.log_info
import com.dkn.dkmp.ytb.pojo.PListMeta
import com.dkn.jvm.ytbtool.YtbIdJava
import com.meilisearch.sdk.Client
import com.meilisearch.sdk.Config
import com.meilisearch.sdk.HttpClient
import com.meilisearch.sdk.Index
import com.takahome.server.p33download.appPara
import com.takahome.server.p35parser.search.YtbVideoDoc
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration.Companion.minutes

interface MeiliSearchServiceIfc {

    /*

输入meili搜索的支持的搜索语法 返回搜索结果
界面上 希望可以在某个目录保存 搜索文件 然后在某个目录中直接看到搜索结果。

 */
    fun searchVideos(q: String, limit: Int? = null): Sequence<YtbVideoDoc>


    fun getVideo(yvid: YtbIdJava): YtbVideoDoc?

    /*
    传入的star=0..5
    0表示星级未知的。
    1-5是5个星级的评分。
    对于搜索星级的事情，可以直接用上面meili接口来实现。

     */
    fun seqStars(star: Int): Sequence<YtbVideoDoc>


    /*
    这个tag可能来自ffbookmark
    或者来自其他书签
    这个也可以通过meili接口来实现。

     */
//    fun getTags(ytbid: YtbId): List<UrlTag>


    /*
    传入一个plist的url
    返回其中的视频的列表
        其中可以包括自定义的list
        也可以通过meili实现。
     */
    fun getVideosInPList(ypid: YtbIdJava): Sequence<YtbVideoDoc>


    /*
    列举所有的ytb plist的列表
    其中甚至可以包括自定义的列表。
            自定义列表的id可以特别化。那么可以用这个区分是否定制的。
            可以通过meili来实现。
     */
    fun listAllYtbPList(): Sequence<PListMeta>


    fun deleteDocsSync(vidx: Index, ids: Sequence<String>) {
        var cnt = 0L
        ids.chunked(1000 * 10)
            .forEach { idsck ->
                vidx.deleteDocuments(idsck)
                    .waitTaskFinished(client)
                cnt += idsck.size
            }
        log_info("step23237 delete docs. idx:${vidx.uid} cnt:${cnt}")
    }

    val client: Client
    val video_index: Index
    val plist_index: Index
    val chan_index: Index


    companion object {

        val _insert_video_query_last_run = AtomicLong(0)


        val curr: MeiliSearchServiceIfc get() = app_meili_search_service


    }


    fun listVideos(yvids: Sequence<YtbIdJava>): Sequence<YtbVideoDoc>
}


val app_meili_search_service: MeiliSearchServiceIfc by lazy {
    /*
    为了一些超时的设置 不得不使用本地类来覆盖jar中的不能修改的参数的类。
     */

    val jsonhandler = MyKtjsonHandler()
    val config = Config(
        appPara.meili_host_url,
        appPara.meili_host_apikey,
        jsonhandler,
    )

    val rwtime = 20.minutes
    val ohc = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)  // 自定义连接超时为15秒
        .readTimeout(rwtime.inWholeSeconds, TimeUnit.SECONDS)     // 自定义读取超时为60秒
        .writeTimeout(rwtime.inWholeSeconds, TimeUnit.SECONDS)    // 自定义写入超时为60秒
//        .callTimeout(2, TimeUnit.MINUTES)      // 自定义整个调用过程不超过2分钟
        .build();

    config.httpClient = HttpClient(config, ohc)

    val mlClient = Client(config)
    val ss = MeiliSearchServiceImpl(mlClient)
    ss.s_init()
    ss
}

