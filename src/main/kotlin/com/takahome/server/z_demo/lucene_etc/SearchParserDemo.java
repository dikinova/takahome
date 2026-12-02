package com.takahome.server.z_demo.lucene_etc;

import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.Query;

public class SearchParserDemo {
    public static void main(String[] args) throws Exception {
        // 1. Everything 风格的搜索语句
        // 含义：文件名包含 report，后缀是 pdf 或 docx，且路径不包含 temp
        String searchInput = "report ext:(pdf OR docx) -path:temp";

        // 2. 创建 Lucene QueryParser (默认搜索字段设为 "filename")
        QueryParser parser = new QueryParser("filename", new StandardAnalyzer());

        // 3. 解析并得到抽象的 Query 对象树
        Query query = parser.parse(searchInput);

        System.out.println("解析出的查询树语法: " + query.toString());
        // 输出示例: +(filename:report) +(ext:pdf ext:docx) -(path:temp)
    }
}