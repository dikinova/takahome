package com.takahome.server.p35parser.solr;

//import com.takahome.server.p35parser.solr.test_old.IVideoSearchDoc;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.core.WhitespaceAnalyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.queryparser.simple.SimpleQueryParser;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.Query;

public class SearchParserDemo3 {

    public static Query getLuceneQuery10(String searchInput) throws ParseException {
        Analyzer wanalyzer = new WhitespaceAnalyzer();
        Analyzer sanalyzer = new StandardAnalyzer();


        // 2. 创建 Lucene QueryParser (默认搜索字段设为 "filename")
        if(true){
            QueryParser parser = new QueryParser(VideoSearchDocIfc.Companion.getQuery_default(), wanalyzer);
            parser.setDefaultOperator(QueryParser.Operator.AND); // 将空格改为 MUST 逻辑
            // 3. 解析并得到抽象的 Query 对象树
            Query query = parser.parse(searchInput);
            return query;
        }

        if(false){
//            QueryParser parser = new QueryParser(IVideoSearchDoc.Companion.getQuery_default(), wanalyzer);
            var field="";
            var parser = new SimpleQueryParser( sanalyzer,field);
            parser.setDefaultOperator(BooleanClause.Occur.MUST); // 将空格改为 MUST 逻辑

            // 3. 解析并得到抽象的 Query 对象树
            Query query = parser.parse(searchInput);
            return query;
        }

        return null;

    }



}



/*


_result_1784579846395_[jT32wRsX_OQ].json

                       mdate
                        udate
                        score 1-5
                        是否todo


对于lucene.Query这样的数据结构，后续我实现eval函数，应该如何做呢 如何方便的处理这种树形的数据结构？

lucene QueryParser将空白逻辑符号和OR都解析为should
可以将这个逻辑修改一下吗 将空白逻辑改为must

原始输入
                (
                (ypid:44_66 AND
                -ypid:bb_bb) AND (-ypid:cc_cc OR ypid:dd_dd) AND (-ypid:eee OR -ypid:fff OR -ypid:ggg) )

解析结果
(+(+ypid:44_66 -ypid:bb_bb) +(-ypid:cc_cc ypid:dd_dd) +(-ypid:eee -ypid:fff -ypid:ggg))


-符号有最高优先级，会保存在occur变量中。此时无论是AND，OR 都会丢失相关信息。
    可以规定 一旦出现-符号 则只能支持AND运算。
对于没有-符号修饰的情况 则使用must OR should 保存到occur变量中。




 */