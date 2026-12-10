package solr.test;

import com.takahome.server.p35parser.solr.VideoSearchDocIfc;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.core.WhitespaceAnalyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.queryparser.simple.SimpleQueryParser;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.Query;

public class SearchParserDemo4 {
    public static void main(String[] args) throws Exception {


        main23();
    }

    public static void main22() throws Exception {
        // 1. Everything 风格的搜索语句
        // 含义：文件名包含 report，后缀是 pdf 或 docx，且路径不包含 temp
        String searchInput = "report2 ext:(pdf OR docx) -path:temp";

        // 2. 创建 Lucene QueryParser (默认搜索字段设为 "filename")
        QueryParser parser = new QueryParser(
                VideoSearchDocIfc.Companion.getQuery_default(),
                new StandardAnalyzer());

        // 3. 解析并得到抽象的 Query 对象树
        Query query = parser.parse(searchInput);

        System.out.println("解析出的查询树语法: " + query.toString());
        // 输出示例: +(filename:report) +(ext:pdf ext:docx) -(path:temp)
    }

    public static void main23() throws Exception {
        // 1. Everything 风格的搜索语句
        // 含义：文件名包含 report，后缀是 pdf 或 docx，且路径不包含 temp
        String ssa = """
                att 
                btt 
                ctt 
                yvid:xyztvz 
                yvid:jT32wR+X_OQ 
                (
                ypid:11_11 OR
                ypid:bb_bb OR ypid:cc_cc )
                
                (
                ypid:22_44 AND
                ypid:bb_bb AND ypid:cc_cc )        
                
                (
                (ypid:33_66 AND
                ypid:bb_bb) AND (ypid:cc_cc OR ypid:dd_dd) AND (ypid:ee ypid:ff ypid:gg) )                                 
                
                
                (
                (ypid:44_66 AND
                -ypid:bb_bb) AND (-ypid:cc_cc +ypid:dd_dd) AND ( ypid:ccc_cc -ypid:"ddd_dd dd-dd") AND (-ypid:eee OR -ypid:fff OR -ypid:ggg) )                                 
                
                (
                ypid:xx_55 AND
                ypid:bb_bb AND ypid:cc_cc OR ypid:dd_dd )     
                
                (mdate:123day AND
                udate:>123day AND
                    (chan:232424 OR
                     chan:@2231312)
                ) AND
                ( score:=4 OR score:>3)
                todo:true
                
                
                
                """;



        var aa="pmWHJr__4S--B4";
        var aa2=QueryParser.escape(aa);

        var ssc= "yvid:%s".formatted(aa2);

        String ssb= """
                
yvid:irOaB83mxIw OR yvid:AnMcB77pDso OR yvid:s3ohKtT04Rg OR yvid:augv09GLTwc OR yvid:rYjrdcWtirM OR yvid:porIZohIH98 OR 
yvid:sfjXfjyh2ds OR yvid:BywDxuL_5vM OR yvid:bZeL1IDM4PM OR yvid:cqjqC_UqBrs OR yvid:KfeMFiYNQZY OR yvid:jUA-r6fSXBc OR yvid:JycGoR0y2As OR yvid:gFbZiIjFmz8 OR yvid:9o1uLlK_ECA OR yvid:aaV7VEVXKdY OR 
yvid:pmWHJr4S-B4 OR yvid:vyH4LtnNCJw OR yvid:epqteQ1dTbI OR yvid:ipdpHVb2vsw OR yvid:SU4XIMKRDXw OR yvid:-Svy6kas24I OR yvid:mxg10G8ijUQ OR yvid:ApYkOrIld9M OR yvid:Zw5teGECnKQ OR yvid:BhzM80G2_VY OR 
yvid:7fR9vIhUGL0 OR yvid:cpOmXeqeIBk OR yvid:CByxMKTxG34 OR yvid:7cfxr4XB6i8 OR yvid:UPuc_zg4QCE OR yvid:om7Bnq1_qEU OR yvid:LZUUZFA_XUg OR yvid:4jtasKjBLeo OR yvid:1MmHIig3cek OR yvid:Gzi1F5T0xwk OR 
yvid:HVazhxoA3b8 OR yvid:xHPp-jMRciY OR yvid:K21yj2lEgrA OR yvid:hPbgVyBKeWs OR yvid:OM3jB_2lW_8 OR yvid:bRZNAzHFvIM OR yvid:XZgiNnGB8m4 OR yvid:8XGIRLwcw4o

                
                
                
                """;


        Query query = getLuceneQuery10(ssc);

        System.out.println("解析出的查询树语法: " + query.toString());
        // 输出示例: +(filename:report) +(ext:pdf ext:docx) -(path:temp)
    }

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