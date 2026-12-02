package com.takahome.server.p35parser.solr


import com.dkn.common.acommon.NN
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.takahome.server.p35parser.search.YtbVideoDoc
//import com.takahome.server.p35parser.solr.test_old.IVideoSearchDoc
import org.apache.lucene.analysis.Analyzer
import org.apache.lucene.analysis.core.WhitespaceAnalyzer
import org.apache.lucene.analysis.standard.StandardAnalyzer
import org.apache.lucene.queryparser.classic.ParseException
import org.apache.lucene.queryparser.classic.QueryParser
import org.apache.lucene.queryparser.simple.SimpleQueryParser
import org.apache.lucene.search.BooleanClause
import org.apache.lucene.search.Query
import org.apache.solr.client.solrj.SolrRequest
import org.apache.solr.client.solrj.impl.Http2SolrClient
import org.apache.solr.client.solrj.request.GenericSolrRequest
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse


fun solrCoreExists(solrUrl: String, solrCore: String): Boolean {
    val client = HttpClient.newHttpClient()

    /*
    http://localhost:8983/solr/admin/cores?action=STATUS

    http://192.168.0.36:5434/solr/admin/cores?action=STATUS


    # 简单探测节点存活状态

curl -s http://localhost:5434/solr/admin/info/system

curl -s -o /dev/null -w "%{http_code}" http://localhost:8983/api/node/health

curl -s -o /dev/null -w "%{http_code}" http://localhost:5434/api/node/health


     */

    val request = HttpRequest.newBuilder()
        .uri(
            URI.create(
//                "$url/admin/cores" + "?action=STATUS&core=${java.net.URLEncoder.encode(coreName, Charsets.UTF_8)}"
                "$solrUrl/admin/cores?action=STATUS"
            )
        )
        .GET()
        .build()

    val response = client.send(
        request,
        HttpResponse.BodyHandlers.ofString()
    )

    if (response.statusCode() != 200) {
        appLogger.error("err50266 Solr Core Admin request failed: HTTP ${response.statusCode()}")
        return false
    }

    val body = response.body()
    val r = body.contains("\"$solrCore\"")
    if (!r) {
        appLogger.error("step56648 r:$r body: $body")
    }
    return r
}


fun solrAddSolrField(solrClient: Http2SolrClient, core: String) {

    val json = """
    {
      "add-field":[
       
      ${solrVideoFieldsSchema}
      ]
    }
""".trimIndent()

    val request = GenericSolrRequest(
        SolrRequest.METHOD.POST,
        "/$core/schema"
    ).withContent(
        json.toByteArray(Charsets.UTF_8),
        "application/json"
    )

    val response = solrClient.request(request, null)
    println(response)
}


@Throws(ParseException::class)
fun getLuceneQuery20(searchInput: String): IQueryParserResult {


    val wanalyzer: Analyzer = WhitespaceAnalyzer()
    val sanalyzer: Analyzer = StandardAnalyzer()

    val VER = 1
    // 2. 创建 Lucene QueryParser (默认搜索字段设为 "filename")
    if (true) {
        val parser = QueryParser(IVideoSearchDoc.query_default, wanalyzer)
        parser.setDefaultOperator(QueryParser.Operator.AND) // 将空格改为 MUST 逻辑
        // 3. 解析并得到抽象的 Query 对象树
        val query = parser.parse(searchInput)

        val r = object : IQueryParserResult {
            override val lucQuery: Query = query

        }
        return r
    }

    if (false) {
//            QueryParser parser = new QueryParser(IVideoSearchDoc.Companion.getQuery_default(), wanalyzer);
        val field = ""
        val parser = SimpleQueryParser(sanalyzer, field)
        parser.setDefaultOperator(BooleanClause.Occur.MUST) // 将空格改为 MUST 逻辑

        // 3. 解析并得到抽象的 Query 对象树
        val query = parser.parse(searchInput)
        AT3.never()

//        return query
    }

    AT3.never()
}


interface IQueryParserResult {

    val lucQuery: Query

}


class SearchResult(
    val q: String,
    val query: Any,
    val videos: List<YtbVideoDoc>
) {

}


interface ISearchResultBase {
    val numFound: Int
    val rsize: Int
    val video_seq: Sequence<YtbMetaJson>
}

class SearchResultV1(
    val q: String,
    override val numFound: Int,
    val videos: List<SolrDocV1>,
    override val rsize: Int,
    val query: Any? = null,
) : ISearchResultBase {


    fun toSimpleStr(): String {
        data class ToStr(val q: String, val numFound: Int, val rsize: Int)

        val r = ToStr(q = q, numFound = numFound, rsize = rsize)
        return r.toString()
    }


    override val video_seq: Sequence<YtbMetaJson>
        get() {

            return videos.asSequence()
                .map { sdoc ->
                    val mj = ktx_json_oneline.decodeFromString(
                        YtbMetaJson.serializer(), sdoc.metaJson.NN("err99021")
                    )
                    mj
                }

        }

    companion object {

    }

}


interface IMeiliSearchServiceV1 {

    fun search_v20(q: String): SearchResult


    companion object {
        lateinit var curr: IMeiliSearchServiceV1

    }


}




