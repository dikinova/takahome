package solr.test_old;

import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.impl.HttpJdkSolrClient;


public class SolrDeleteAll {
    public static void main(String[] args) throws Exception {
        String solrUrl = "http://localhost:8983/solr/your_core_name";
        SolrClient solrClient = new HttpJdkSolrClient.Builder(solrUrl).build();

        // 删除所有文档
        solrClient.deleteByQuery("*:*");
        // 提交变更
        solrClient.commit();

        System.out.println("已删除全部文档");
        solrClient.close();
    }
}