package solr.test_old.test2

import org.apache.solr.client.solrj.SolrClient
import org.apache.solr.client.solrj.impl.HttpJdkSolrClient

import org.apache.solr.common.SolrInputDocument


fun main() {


    val client: SolrClient = HttpJdkSolrClient.Builder(
//        "http://solr:8983/solr"
        "http://localhost:8983/solr"
    ).build()


    val doc = SolrInputDocument().apply {
        addField("id", "abc123")
        addField("title", "中文全文搜索測試")
        addField("mtime", "2026-10-11T00:00:00Z")
    }

    client.add("files", doc)
    client.commit("files")


}