package com.takahome.server.p35parser.meili

import com.dkn.common.acommon.WDQ_
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.dkmp.ytb.pojo.PListMeta
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.meilisearch.sdk.Client
import com.meilisearch.sdk.Index
import com.meilisearch.sdk.SearchRequest
import com.meilisearch.sdk.model.DocumentsQuery
import com.meilisearch.sdk.model.SearchResult
import com.meilisearch.sdk.model.TaskInfo
import com.takahome.server.p33download.appPara
import com.takahome.server.p35parser.meili.test1.ResultMeiliDocs
import com.takahome.server.p35parser.meili.test1.mapToYtbVideoDoc
import com.takahome.server.p35parser.search.YtbDoc2KeyPojo
import com.takahome.server.p35parser.search.YtbVideoDoc
import kotlinx.serialization.serializer
import java.util.stream.Collectors

class MeiliSearchServiceImpl(val mlClient: Client) : MeiliSearchServiceIfc {

    val PageLmt = 1000

    override val client get() = mlClient

    override val video_index: Index by lazy {
        val index = client.index(app_meili_video_index)
        index
    }
    override val plist_index: Index by lazy {
        val index = client.index(app_meili_plist_index)
        index
    }

    override val chan_index: Index by lazy {
        val index = client.index(app_meili_chan_index)
        index
    }

    fun TaskInfo.waitForTask_(): TaskInfo {
        client.waitForTask(this.taskUid, Client.timeoutInMs_30m)
        return this

    }

    private fun Index.s_init_common_Settings() {
        val task = this.updateSettings(this.settings.apply {
            setDisplayedAttributes(arrayOf("*"))
        }).waitForTask_()
    }


    fun s_init() {
        val dummy_id = "video_123"
        val dummy_doc = """[{"id": "$dummy_id","chash":1234, "title": "My Video"}]"""

        run {
            /*
            meili需要进行全文检索的字段
            id
            title
            description
            channel
            */


            //通过插入demo文档 会自动创建对应的index 然后删除该文档 index还会继续保留。
            video_index.addDocuments(dummy_doc).waitTaskFinished(client)
            video_index.deleteDocument(dummy_id).waitTaskFinished(client)

            video_index.updateFilterableAttributesSettings(
                arrayOf(
                    "id",
                    "star",
                    "tags",
                )
            ).waitTaskFinished(client)

            video_index.updateSearchableAttributesSettings(
                arrayOf(
                    "star",
                    "tags",
                    "id",
                    "title",
                    "meta_json.ytb_info_json.channel",
                    "meta_json.ytb_info_json.description",
                )
            ).waitTaskFinished(client)

            video_index.updateSettings(video_index.settings.apply {
                pagination.maxTotalHits = PageLmt

            }).waitTaskFinished(client)

            video_index.s_init_common_Settings()

        }


        plist_index.addDocuments(dummy_doc).waitTaskFinished(client)

        plist_index.s_init_common_Settings()

        chan_index.addDocuments(dummy_doc).waitTaskFinished(client)

        chan_index.s_init_common_Settings()


    }

    override fun searchVideos(q: String, limit: Int?): Sequence<YtbVideoDoc> {
        if (true) {
            val index = video_index
            val sr: String = index.rawSearch(
                SearchRequest(q)
                    .setShowMatchesPosition(true)
                    .setLimit(limit ?: appPara.search_page_max_lmt)
            )

            val srzv = ktx_json_oneline.decodeFromString(serilizer_SRVideos, sr)
            return srzv.hits.asSequence()
        }

        if (false) {
            //这个功能是可以运行的 但是分页数据似乎很小。
            val sr: SearchResult = video_index.search(q)
            val vdocs = sr.hits.map { mapToYtbVideoDoc(it) }
            return vdocs.asSequence()
        }

        AT3.never()
    }

    override fun getVideo(yvid: YtbIdJava): YtbVideoDoc? {
        /*
        todo 可能存在多个。如此应该，返回分辨率最大者。
         */
        val docs = listVideos(sequenceOf(yvid)).toList()
        return if (docs.isEmpty()) null else docs[0]
    }

    override fun seqStars(star: Int): Sequence<YtbVideoDoc> {
        /*
        limit
        缺点：数据量大时性能差；受 maxTotalHits 硬限制
         */
        ATAssert(star in 0..5) { "err59171 $star" }
        val index = video_index

        val sr: String = index.rawSearch(
            SearchRequest("")
                .setShowMatchesPosition(true)
                .setLimit(PageLmt)
                .setFilter(arrayOf(""" star = $star  """))
        )

        val srzv = ktx_json_oneline.decodeFromString(serilizer_SRVideos, sr)
        return srzv.hits.asSequence()
    }


    override fun listVideos(yvids: Sequence<YtbIdJava>): Sequence<YtbVideoDoc> {

        return yvids.chunked(100) { chunk: List<YtbIdJava> ->
            val ids: List<String> = chunk.map { it.id }

            // 构建 filter 表达式: id IN ["id1", "id2", "id3"]
            val filterExpr = "id IN [" + ids.drop(0).stream()
                .map<String?> { id: String -> id.WDQ_ }
                .collect(Collectors.joining(", ")) + "]"

            val query: DocumentsQuery = DocumentsQuery().apply {
                limit = PageLmt
                filter = arrayOf(filterExpr)
            }

            /*

        {
            "results": [

            ],
            "offset": 0,
            "limit": 20,
            "total": 10
        }
             */
            val rscos = video_index.getRawDocuments(query)
            val rscos2 = ktx_json_oneline.decodeFromString(resultDocVideoSRL, rscos)

            rscos2.results.asSequence()

        }.flatten()

    }

    override fun getVideosInPList(ypid: YtbIdJava): Sequence<YtbVideoDoc> {
        val plist = plist_index.getDocument(ypid.id, PListMeta::class.java)
        return listVideos(plist.videos.map { it.yvid.toYtbIdJava() }.asSequence())
    }


    override fun listAllYtbPList(): Sequence<PListMeta> {
        val rdoc = plist_index.getRawDocuments(DocumentsQuery().setLimit(PageLmt))
        val rscos = ktx_json_oneline.decodeFromString(resultDocPListSRL, rdoc)
        return rscos.results.asSequence()
    }


    companion object {

    }

}

val serilizer_SRVideos = serializer<SearchResponse<YtbVideoDoc>>()

val resultDocVideoSRL = ResultMeiliDocs.Companion.serializer(YtbVideoDoc.Companion.serializer())
val resultDocPListSRL = ResultMeiliDocs.Companion.serializer(PListMeta.Companion.serializer())

val resultDoc2KeySRL = ResultMeiliDocs.Companion.serializer(YtbDoc2KeyPojo.Companion.serializer())




