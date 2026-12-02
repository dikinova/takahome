@file:Suppress("ConstantConditionIf")

package com.takahome.server.p35parser.solr

//import org.apache.solr.client.solrj.request.SolrQuery
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.log_info
import com.dkn.jvm.dcommon.AT2
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p35parser.search.YtbDoc2KeyPojo
import com.takahome.server.p35parser.search.log_solr_a
import com.takahome.server.p35parser.search.log_solr_b
import org.apache.solr.client.solrj.SolrClient
import org.apache.solr.client.solrj.SolrQuery
import org.apache.solr.client.solrj.SolrRequest
import org.apache.solr.client.solrj.impl.Http2SolrClient
import org.apache.solr.client.solrj.request.QueryRequest
import org.apache.solr.client.solrj.response.QueryResponse
import org.apache.solr.common.SolrDocument
import java.net.http.HttpClient
import java.util.concurrent.TimeUnit


class SolrSchemaInfo(val schemaHash: String)
interface SolrRepoIfc {

    val videoCore: String// get() = "taka_video"

    val solrClient: SolrClient

    val solrUrl: String

    fun delete_all_video(commit: Boolean = true) {

        // 删除所有文档
        solrClient.deleteByQuery(videoCore, "*:*")

        if (commit) {
            // 提交变更
            solrClient.commit(videoCore)
        }

        log_solr_a.log("已删除全部文档")
    }

    fun commit_video() {
        solrClient.commit(videoCore)

    }


    fun addBean(obj: Any, commit: Boolean = false) {
        solrClient.addBean(videoCore, obj)

        if (commit) {
            solrClient.commit(videoCore)
        }
    }


    fun fetchVideoCount(): Long {
        // 1. 构建查询：匹配所有文档
        val query = SolrQuery("*:*")
        // 2. 关键：设置 rows=0，不获取实际文档，只取总数
        query.setRows(0)
        // 3. 执行查询
        val response: QueryResponse = solrClient.query(videoCore, query)
        // 4. 获取总数
        val totalDocs = response.getResults().getNumFound()
        if (false) {
            println("文档总数: $totalDocs")
        }
        return totalDocs

    }

    val schema_info_id: String
        get() {
            val infoId = "_schema_info"
            return infoId
        }

    fun fetchSchemaInfoObj(): SolrSchemaInfo? {
        /*
            保存schema内容的object
    {
        id=_schema_info
        chash=0
        title=hash-md5-str
    }
         */
        val infoId = schema_info_id// "_schema_info"
        val objs = queryByIdsFull(listOf(infoId)).toList()

        return when {
            objs.isEmpty() -> {
                null
            }

            else -> {
                val sdoc = objs[0]
                SolrSchemaInfo(schemaHash = sdoc.title!!)
            }
        }


    }

    fun addDocsSync(
        docs: Collection<SolrDocV1>,
        commit: Boolean = true,
    ) {
        val core = videoCore

        if (docs.isEmpty()) return

        solrClient.addBeans(core, docs)
        if (commit) {
            solrClient.commit(core)
        }
        log_solr_b.log("step77437 solr add or update ${docs.size}")

        AT2.recordCnt(TakaServerLogEvent.v2332_SolrAddOrUpdate, inc = docs.size, t = true)

    }

    private fun queryAllDocs(
        core: String,
        pageSize: Int = 1000,
    ): Sequence<SolrDocument> = sequence {
        var start = 0

        while (true) {
            val query = SolrQuery("*:*").apply {
                setFields("id", "chash")
                rows = pageSize
                this.start = start
            }

            val response = solrClient.query(core, query)
            val docs = response.results

            for (doc in docs) {
                yield(doc)
            }

            if (docs.size < pageSize) {
                break
            }

            start += docs.size
        }
    }

    fun deleteDocsSync(ids: Sequence<String>) {
        val ids = ids.toList()
        deleteByIds(solrClient, videoCore, ids)
        log_solr_b.log("step77437 solr delete ${ids.size}")

        AT2.recordCnt(TakaServerLogEvent.v2332_SolrDelete, inc = ids.size, t = true)

    }

    private fun deleteByIds(
        solrClient: SolrClient,
        core: String,
        ids: List<String>,
    ) {
        if (ids.isEmpty()) return

        solrClient.deleteById(core, ids)
        solrClient.commit(core)
    }


    fun queryByIdsFull(
        ids: List<String>,
    ): Sequence<SolrDocV1> {
        val core = videoCore
        if (ids.isEmpty()) return emptySequence()

        val query = SolrQuery().apply {
            /*
            用拼接字符串的方式构造qstr
            从而造成http get请求过长的问题。需要改成post method。
             */
            setQuery("{!terms f=id}${ids.joinToString(",")}")
//            setFields("id", "chash")
            rows = ids.size

        }

        val request = QueryRequest(query, SolrRequest.METHOD.POST)
        val response = request.process(solrClient, core)

        AT2.recordCnt(TakaServerLogEvent.v2332_SolrQueryIdFull, inc = ids.size, t = true)

        val r = response.results
            .asSequence()
            .map { doc: SolrDocument ->
                val jsonstr = doc.jsonStr()
                val sdoc = ktx_json_oneline.decodeFromString(SolrDocV1.serializer(), jsonstr)

                sdoc
            }
        return r
    }


    fun queryByIds(
        ids: List<String>,
    ): Sequence<YtbDoc2KeyPojo> {
        val core = videoCore
        if (ids.isEmpty()) return emptySequence()

        val query = SolrQuery().apply {
            /*
            用拼接字符串的方式构造qstr
            从而造成http get请求过长的问题。需要改成post method。
             */
            setQuery("{!terms f=id}${ids.joinToString(",")}")
            setFields("id", "chash")
            rows = ids.size

        }

        val request = QueryRequest(query, SolrRequest.METHOD.POST)
        val response = request.process(solrClient, core)

        AT2.recordCnt(TakaServerLogEvent.v2332_SolrQueryId, inc = ids.size, t = true)

        val r = response.results
            .asSequence()
            .map { doc: SolrDocument ->
                val id = doc.getFieldValue("id") as String
                val title = doc.getFieldValue("chash") as Long

                val ydk = YtbDoc2KeyPojo(id = id, chash = title)
                ydk
            }
        return r
    }

    companion object {
        lateinit var curr: SolrRepoIfc

        fun buildCurr(solrUrl: String, core: String): SolrRepoIfc {

            /*
            最开始使用的 HttpJdkSolrClient
            后来在adddoc的时候 出现pip closed之类的错误
            只好改为使用 Http2SolrClient

//            val client: SolrClient = HttpJdkSolrClient.Builder(
//                solr_url,
//            ).build()

             */

//            val http2solrClient = Http2SolrClient.Builder(
//                solrUrl
//            ).build()


            val http2solrClient = Http2SolrClient.Builder(solrUrl)
                .withConnectionTimeout(10, TimeUnit.SECONDS)
                .withRequestTimeout(10, TimeUnit.SECONDS)
                .withIdleTimeout(120, TimeUnit.SECONDS)
                .build()

            val r = object : SolrRepoIfc {
                override val videoCore: String = core
                override val solrClient: SolrClient = http2solrClient
                override val solrUrl: String = solrUrl

            }
            curr = r
            return r
        }
    }

}

val svdocV2_dummy by lazy {
    SolrDocV1().apply {
        id = "dummy"
        title = "dummy"
        note = "dummy"
        likec = 0L

    }
}


fun SolrRepoIfc.pingSolrServer(): String? {
    /*


     */

    val http2solrClient = solrClient// Http2SolrClient.Builder(solrUrl).build()

    try {
        val response = http2solrClient.ping(videoCore)
        log_info("step35729 Solr connected: ${response.status} ${response.status == 0}")
        if (response.status == 0) {
            return null
        } else {
            return "err69424 bad status. ${response.status}"
        }
    } catch (e: Exception) {
        return ("err69097 Solr connection failed exception: $solrUrl ${e.message}")
    }
}


fun SolrRepoIfc.checkInfoSolrHttpServer(): String? {
    /*
    2. 如果只想檢測 HTTP 服務是否可訪問
    這種方式檢測的是 HTTP 服務是否能響應，不代表指定的 Core 一定正常。
    如果你的目的是在 Takahome 啟動時確認 Solr 是否就緒，我推薦使用 ping()。
另外，建議設定合理的連接超時，避免 Solr 尚未啟動時應用一直等待。

     */
    val client: HttpClient = HttpClient.newHttpClient()

    val request = java.net.http.HttpRequest.newBuilder()
        .uri(java.net.URI.create("$solrUrl/admin/info/system"))
        .GET()
        .build()

    try {
        val response = client.send(
            request,
            java.net.http.HttpResponse.BodyHandlers.discarding()
        )

        log_info("step95250 HTTP status: ${response.statusCode()}")
        if (response.statusCode() != 200) {
            return "err95248 bad status code ${response.statusCode()}"
        }
        return null
    } catch (e: Exception) {
        return ("err74995 Solr unavailable: $solrUrl ${e.message}")
    }
}
