package com.takahome.server.z_demo.lucene_etc;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.core.WhitespaceAnalyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.Query;

public class SearchParserDemo2 {
    public static void main(String[] args) throws Exception {


        main23();
    }

    public static void main22() throws Exception {
        // 1. Everything 风格的搜索语句
        // 含义：文件名包含 report，后缀是 pdf 或 docx，且路径不包含 temp
        String searchInput = "report2 ext:(pdf OR docx) -path:temp";

        // 2. 创建 Lucene QueryParser (默认搜索字段设为 "filename")
        QueryParser parser = new QueryParser("filename", new StandardAnalyzer());

        // 3. 解析并得到抽象的 Query 对象树
        Query query = parser.parse(searchInput);

        System.out.println("解析出的查询树语法: " + query.toString());
        // 输出示例: +(filename:report) +(ext:pdf ext:docx) -(path:temp)
    }

    public static void main23() throws Exception {
        // 1. Everything 风格的搜索语句
        // 含义：文件名包含 report，后缀是 pdf 或 docx，且路径不包含 temp
        String searchInput = """
                att btt ctt yvid:xyztvz 
                yvid:jT32wR+X_OQ (
                ypid:PL6nx9Bqvv4wvPXQB90q9i_coF7U849db3 OR
                ypid:PL6nx9Bqvv4wvPXQB90q9i_coF7U849dxx )
                (mdate:123day AND
                udate:>123day AND
                    (chan:232424 OR
                     chan:@2231312)
                ) AND
                ( score:=4 OR                score:>3)
                todo:true
                
 
                        
                """;



        Analyzer wanalyzer = new WhitespaceAnalyzer();
        Analyzer sanalyzer = new StandardAnalyzer();


        // 2. 创建 Lucene QueryParser (默认搜索字段设为 "filename")
        QueryParser parser = new QueryParser("filename", wanalyzer);

        // 3. 解析并得到抽象的 Query 对象树
        Query query = parser.parse(searchInput);

        System.out.println("解析出的查询树语法: " + query.toString());
        // 输出示例: +(filename:report) +(ext:pdf ext:docx) -(path:temp)
    }




}


/*


_result_1784579846395_[jT32wRsX_OQ].json

                       mdate
                        udate
                        score 1-5
                        是否todo


对于lucene.Query这样的数据结构，后续我实现eval函数，应该如何做呢 如何方便的处理这种树形的数据结构？


 */