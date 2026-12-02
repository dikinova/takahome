package com.takahome.server.z_demo.lucene_etc;

import org.apache.lucene.document.Document;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.TermQuery;

public class QueryEval {

    public static boolean eval(Query query, Document doc) {
        return switch (query) {
            // 叶子节点处理
            case TermQuery t -> 
                doc.get(t.getTerm().field()).equals(t.getTerm());
                
//            case RangeQuery r -> {
//                int val = Integer.parseInt(doc.get(r.getField()));
//                yield val >= r.getMin() && val <= r.getMax();
//            }

            // 分支节点处理：自顶向下递归评估
            case BooleanQuery b -> {
                for (var clause : b.clauses()) {
                    boolean subResult = eval(clause.getQuery(), doc);
                    if (clause.getOccur() == BooleanClause.Occur.MUST && !subResult) yield false;
                    if (clause.getOccur() == BooleanClause.Occur.MUST_NOT && subResult) yield false;
                }
                yield true;
            }

            default -> throw new UnsupportedOperationException("Unknown query type");
        };
    }
}