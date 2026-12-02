package solr.test_old;

import org.apache.solr.client.solrj.beans.Field;

public class SolrVDoc23 {
    @Field
    public String id;
    @Field
    public String title;
    @Field
    public String note;

    // 省略 getter/setter 和构造方法
}