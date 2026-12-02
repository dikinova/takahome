package com.takahome.server.p35parser.solr

import com.dkn.jvm.dcommon.AT3
import com.takahome.server.p35parser.search.log_solr_b
import org.apache.solr.client.solrj.SolrQuery
import org.apache.solr.client.solrj.response.QueryResponse
import org.apache.solr.common.params.ModifiableSolrParams

fun SolrSearchServiceIfc.Companion.buildSolrSearchService(
    maxRows: Int = 300,
): SolrSearchServiceIfc {

    val repo = SolrRepoIfc.curr

    val r = object : SolrSearchServiceIfc {

        override fun searchV20(qstr: String, searchType: SolrSearchType): SearchResultV1 {
            /*
setRows(111)：最多返回 111 條。
    response.results.numFound：仍然可以得到符合條件的總數，例如 10,000。
    Solr 仍然需要執行查詢，不能保證只處理 111 條文檔就完成。
             */

            fun searchVideo(qstr: String): QueryResponse {

                fun querya(): SolrQuery {
                    val query = SolrQuery(qstr)
                    //缺省是OR关系 此处修改为and关系
                    query.set("q.op", "AND")
                    query.setRows(maxRows)
                    return query
                }

                fun queryb(): QueryResponse {
                    /*
                    建議： 如果你正在設計自己的搜索接口，希望直接接收 q=...&sort=...&rows=... 字符串，
                    先將它解析成 ModifiableSolrParams，再傳給 solrClient.query()。這樣更適合動態參數。

                    val params = ModifiableSolrParams()
                        .set("q", "hello")
                        .set("defType", "edismax")
                        .set("qf", "title^3 chan note")
                        .set("sort", "mtime desc")
                        .set("rows", "100")

                    val response = solrClient.query("taka_video", params)

                     */
                    val params = ModifiableSolrParams()
                        .set("q", qstr)
                        .set("sort", "ud desc")
                        //---------------------------------
                        .set("q.op", "AND")
                        .set("rows", "$maxRows")
                        .set("defType", "edismax")
                        .set("qf", "title^3 chan note")


                    val response = repo.solrClient.query(repo.videoCore, params)
                    return response
                }

                log_solr_b.log { "step54413 search begin. q:$qstr" }

                val VER = 1
                when (VER) {

                    2 -> {
                        return queryb()
                    }


                    1 -> {
                        val query = querya().set("defType", "edismax")
                            .set("qf", "title^3 chan note ")
//                            .set("qf", "title note")

                        return repo.solrClient.query(repo.videoCore, query)

                    }

                    0 -> {
                        val query = querya()
                            //.set("defType", "edismax")
                            .set("df", "content")

                        return repo.solrClient.query(repo.videoCore, query)

                    }

                    else -> AT3.never()

                }


            }

            val response = searchVideo(qstr)

            val videos: List<SolrDocV1> =
                response.getBeans(SolrDocV1::class.java)

            when {
                searchType == SolrSearchType.hasMetaJson -> {

                    val videosOk = videos.filter { it.metaJson != null }
                    val badCnt = videos.size - videosOk.size

                    if (false) {
                        println("q = ${qstr}")
                        println("numFound = ${response.results.numFound}")
                        println("returned = ${response.results.size}")
                    }

                    val sr = SearchResultV1(
                        q = qstr,
                        query = null,
                        numFound = response.results.numFound.toInt() - badCnt,
                        rsize = videosOk.size,
                        videos = videosOk
                    )

                    log_solr_b.log { "step54413 search end. ${sr.toSimpleStr()}" }

                    return sr

                }

                else -> AT3.never()
            }


        }

    }
    curr = r
    return r
}