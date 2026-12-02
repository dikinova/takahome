package solr.test_old;

import org.apache.solr.client.solrj.SolrClient;


import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.impl.HttpJdkSolrClient;
//import org.apache.solr.client.solrj.request.SolrQuery;
import org.apache.solr.client.solrj.response.QueryResponse;

public class SolrDocCount {
    public static void main(String[] args) throws Exception {
        String solrUrl = "http://localhost:8983/solr/your_core_name";
        SolrClient solrClient = new HttpJdkSolrClient.Builder(solrUrl).build();

        // 1. 构建查询：匹配所有文档
        SolrQuery query = new SolrQuery("*:*");
        // 2. 关键：设置 rows=0，不获取实际文档，只取总数
        query.setRows(0);

        // 3. 执行查询
        QueryResponse response = solrClient.query(query);

        // 4. 获取总数
        long totalDocs = response.getResults().getNumFound();
        System.out.println("文档总数: " + totalDocs);

        solrClient.close();
    }
}