@file:Suppress("VerboseNullabilityAndEmptiness")

package com.takahome.server.p35parser.meili.etc

import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.wrapDoubleQuotes
import com.meilisearch.sdk.Client
import com.meilisearch.sdk.Config
import com.meilisearch.sdk.Index
import com.meilisearch.sdk.model.DocumentsQuery
import com.takahome.server.p35parser.meili.MyMeiliCtt.meili_host_apikey
import com.takahome.server.p35parser.meili.MyMeiliCtt.meili_host_url
import com.takahome.server.p35parser.meili.resultDoc2KeySRL
import com.takahome.server.p35parser.meili.test1.ResultMeiliDocs
import com.takahome.server.p35parser.search.YtbDoc2KeyPojo
import kotlin.math.min

object MeilisearchIdFetcher {
    // 替换为你的 Meilisearch 服务地址和 API Key
    private val MEILI_URL = meili_host_url // "http://localhost:7700";
    private val MEILI_APIKEY = meili_host_apikey // "YOUR_MASTER_OR_ADMIN_KEY";
    private const val INDEX_UID = "ytb-video" // 替换为你的 Index 名称

    @JvmStatic
    fun main(args: Array<String>) {
        try {
            // 1. 初始化 Meilisearch 客户端
            val config = Config(MEILI_URL, MEILI_APIKEY)
            val client = Client(config)
            val index = client.index(INDEX_UID)

            // 2. 拉取所有 ID
            val allIds = getAllDocKeys(index)

            // 3. 打印结果
            println("----------------------------------------")
            println("成功拉取到的 ID 总数量: " + allIds.size)
            println("前 10 个 ID 示例: " + allIds.subList(0, min(10, allIds.size)))
            println("----------------------------------------")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    /**
     * 分页遍历获取指定 Index 下的所有文档 ID
     */
    @Throws(Exception::class)
    fun getAllDocKeys(
        index: Index,
        ids: List<String>? = null
    ): List<YtbDoc2KeyPojo> {
        val allIds = ArrayList<YtbDoc2KeyPojo>()

        var offset = 0
        val limit = 1000 * 5 // 每页拉取 1000 条（建议值：500 ~ 1000）
        var hasMore = true

        while (hasMore) {
            // 配置文档查询参数：仅返回 id 字段，提升传输速度并节省内存
            val query = DocumentsQuery()
                .setOffset(offset)
                .setLimit(limit)
                .setFields(arrayOf<String>("id", "chash")) // 关键点：只拉取 id chash 字段
                .let { q ->
                    when {
                        ids == null || ids.isEmpty() -> q
                        else -> {
                            val idstr = "id IN [${ids.joinToString(",") { it.wrapDoubleQuotes() }}]"
                            q.setFilter(arrayOf(idstr))
                        }
                    }
                }

            val rstr = index.getRawDocuments(query)
            val rscos: ResultMeiliDocs<YtbDoc2KeyPojo> = ktx_json_oneline.decodeFromString(resultDoc2KeySRL, rstr)
            val rawDocuments = rscos.results
            allIds.addAll(rawDocuments)

            if (rawDocuments.size == 0) {
                break
            }

            // 判断是否还有下一页
            if (rawDocuments.size < limit) {
                hasMore = false // 返回数量小于 limit，说明已拉取到最后一页
            } else {
                offset += limit // 累加偏移量，准备拉取下一页
            }
        }

        return allIds
    }
}