@file:OptIn(ExperimentalUuidApi::class, ExperimentalSerializationApi::class)

package com.takahome.server.p35parser.meili.test1

import com.dkn.common.acommon.SysBaseIfc
import com.dkn.common.acommon.WDQ_
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.build_atsys_demo_jvm
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.meilisearch.sdk.Client
import com.meilisearch.sdk.Config
import com.meilisearch.sdk.SearchRequest
import com.meilisearch.sdk.model.DocumentsQuery
import com.takahome.server.p35parser.meili.*
import com.takahome.server.p35parser.meili.etc.MeilisearchIdFetcher
import com.takahome.server.p35parser.search.YtbVideoDoc
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import kotlinx.serialization.serializer
import java.util.stream.Collectors
import kotlin.math.absoluteValue
import kotlin.math.pow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


fun main(args: Array<String>) = Main.main(args)

object Main {
    @Throws(Exception::class)
    @JvmStatic
    fun main(args: Array<String>) {

        SysBaseIfc.curr = SysBaseIfc.build_atsys_demo_jvm()
        // Connect
        val mc = MyMeiliCtt

        val client = Client(
            Config(
//                "http://localhost:7700",
                mc.meili_host_url,
                mc.meili_host_apikey,
                //            System.getenv(),
                //            System.getenv("hellomeili")
                MyKtjsonHandler(),

                )
        )

        // Add documents
        val documents = "[" +
                "{\"id\": 1, \"title\": \"The Matrix\", \"year\": 1999}," +
                "{\"id\": 2, \"title\": \"Inception\", \"year\": 2010}," +
                "{\"id\": 3, \"title\": \"Interstellar\", \"year\": 2014}" +
                "]"

        val index = client.index("movies")
        val task = index.addDocuments(documents).waitTaskFinished(client)
//        mlClient.waitForTask(task.getTaskUid(), Client.timeoutInMs_10m)

        // Search
        val results = index.search("inter")
        println(results.getHits())

        ftest_meili001(client)
    }
}


fun ftest_meili001(client: Client) {
    val vidx = client.index("ytb-video-tmp")

    vidx.deleteAllDocuments().waitTaskFinished(client)

    val ids = (0..9).map { Uuid.random().toString() }
    val yvdocs = ids.mapIndexed { index, it ->

        val yij = YtbInfoJsonJava(
            id = it,
            title = "hello world $index",
            description = "this description desc$index",
            channel = "channel chan$index",

            )

        val title = "hello world title$index"

        YtbVideoDoc(
            id = it,
            title = title,
            star = index % 6,
            tags = if (index % 4 == 0) {
                listOf("L4; L5; abc; L-downloading", "L4", "todo", "L-downloading", "abcd")
            } else {
                emptyList<String>()
            },
            meta_json = YtbMetaJson(
                yvid = it,
                name = title,
                ytb_info_json = yij,

                ).apply {
            },
            ytb_info_json = yij,
            file_path = "/test/abc/file$index",
        ).apply {
            chash = Long.MAX_VALUE
        }
    }

    val task = vidx.addDocuments(ktx_json_oneline.encodeToString(yvdocs))
        .waitTaskFinished(client)

    /*
主键（Primary Key）：此操作依赖文档的主键（Primary Key），默认情况下 Meilisearch 会查找名为 id 的字段。
如果你的文档主键使用其他名称（例如 movie_id），在创建索引时需进行相应配置。

获取单个文档
     */


    val yvdoc = vidx.getDocument(ids[2], YtbVideoDoc::class.java)
//    println(rs)
//    val yvdoc = dkn_json.decodeFromString<YtbVideoDoc>(rs)
    ATAssert(yvdoc.id == ids[2] && yvdoc.title.length > 2)

    /*
    批量获取多个文档
     */
    val utask = vidx.updateFilterableAttributesSettings(arrayOf("id", "star", "tags"))
        .waitTaskFinished(client)

    val sr2: String = vidx.rawSearch("chan1")
    val srzv = ktx_json_oneline.decodeFromString(serilizer_SRVideos, sr2)
    ATAssert(srzv.hits[0].chash == Long.MAX_VALUE)


    val idss = MeilisearchIdFetcher.getAllDocKeys(vidx)

    val sr1 = vidx.search("chan1")
    val docs01 = sr1.hits.map {
        val doc = mapToYtbVideoDoc(it)
        // 将 Map 转换为 JsonTree，再 decode 为对象
//        val jsonElement = dkn_json.encodeToJsonElement(it)
//        val doc: YtbVideoDoc = dkn_json.decodeFromJsonElement(YtbVideoDoc.serializer(),jsonElement)

//        val jstr = dkn_json.encodeToString(it)
//        val doc = dkn_json.decodeFromString(YtbVideoDoc.serializer(), jstr)
//        Properties.decodeFromMap(YtbVideoDoc.serializer(), it)
        doc

    }
    ATAssert(sr1.hits.size > 0) { "err53890" }


    // 假设要查询的 ID 列表
//    val ids = listOf<String>("id1", "id2", "id3")

// 构建 filter 表达式: id IN ["id1", "id2", "id3"]
    val filterExpr = "id IN [" + ids.drop(1).stream()
        .map<String?> { id: String -> id.WDQ_ }
        .collect(Collectors.joining(", ")) + "]"

    val query: DocumentsQuery =
        DocumentsQuery().apply {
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
    val rdoc = vidx.getRawDocuments(query)
    val resVideoSRL = ResultMeiliDocs.serializer(YtbVideoDoc.serializer())
    val rscos = ktx_json_oneline.decodeFromString(resVideoSRL, rdoc)
//    val rscos = vidx.getDocuments(query, String::class.java)
    ATAssert(rscos.results.size == ids.size - 1)
//
//    val rsa0=(rscos.results[0])
//
//    val gson = Gson()
//    fun map_to_video(map: Map<String, Any>): YtbVideoDoc {
//
//        // 先转 Json 字符串，再转对象
//        val jsonString = gson.toJson(map)
//        val user = gson.fromJson(jsonString, YtbVideoDoc::class.java)
//        return user
//
//        // 1. 将 Map 转换为 JsonObject
////        val jsonObject = dkn_json.encodeToJsonElement(YtbVideoDoc.serializer(), m)
////
////        // 2. 将 JsonObject 转换为对象
////        val user = dkn_json.decodeFromJsonElement(YtbVideoDoc.serializer(), jsonObject)
////        return user
//    }
//
//    val rvvsa = rscos.results.map {
//        map_to_video(it as Map<String, Any>)
//    }.toList()

    run {
        val rscos2 = vidx.getDocuments(YtbVideoDoc::class.java)
        ATAssert(rscos2.results.size == ids.size)

        ATAssert(rscos2.results[0].id.isNotEmpty()) { "err41240" }
    }

    /*
    kotlin序列化工具 如何将对象从Map转换为对象？
     */

//    val rss = vidx.getRawDocuments(query)
//    val rscos = dkn_json.decodeFromString<ResultVideos>(rss)
//    ATassert(rscos.results.size == ids.size - 1)


    /*


     */

    ; run {

        val index = vidx
        val star = 4
        val tag = "abcd"

        val sr = index.rawSearch(
            SearchRequest("")
                .setShowMatchesPosition(true)
                .setFilter(arrayOf(""" id $meili_ISNOTEMPTY AND star = $star AND tags ="$tag" """))
        )

        val srSRL = serializer<SearchResponse<YtbVideoDoc>>()

        val sr2 = ktx_json_oneline.decodeFromString(srSRL, sr)

//        val docs = sr.hits.map { m ->
//            val str = JSON.toJSONString(m)
//            dkn_json.decodeFromString(YtbVideoDoc.serializer(), str)
////            Properties.decodeFromMap(YtbVideoDoc.serializer(),m)
//        }

        println(sr2)


    }


}


fun mapToYtbVideoDoc(map: Map<String, Any?>): YtbVideoDoc {
    // 1. 先将原生的 Map<String, Any?> 手动/递归转为 kotlinx.serialization 的 JsonObject
    val jsonObject = mapToJsonObjectSimpleB(map)
    // 2. 使用 Json 反序列化
    return ktx_json_oneline.decodeFromJsonElement<YtbVideoDoc>(jsonObject)
}

fun mapToJsonObjectSimpleB(map: Map<String, Any?>): JsonObject {
    return JsonObject(map.mapValues { (_, value) ->
        when (value) {
            null -> JsonNull
            is String -> JsonPrimitive(value)
            is Double -> {
                val v = value.toLong()
                assert((value - v).absoluteValue < 10.0.pow(-5.0)) { "err81735" }
                JsonPrimitive(v)
            }

            is Number -> JsonPrimitive(value)
            is Boolean -> JsonPrimitive(value)
            is Map<*, *> -> mapToJsonObjectSimpleB(value as Map<String, Any?>)
            is ArrayList<*> -> JsonArray((value).map { e ->
                assert(e is String) { "err97557" }
                JsonPrimitive(e.toString())
            }
            )

            else -> JsonPrimitive(value.toString())
        }
    })
}


val meili_ISNOTEMPTY = "IS NOT EMPTY"

@Serializable
class ResultMeiliDocs<T>(
    val results: List<T>,
    val offset: Int? = null,
    val limit: Int? = null,
    val total: Int? = null,
) {
    companion object {

    }
}

