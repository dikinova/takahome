package com.takahome.server.p35parser.solr

import com.dkn.common.acommon.NN
import com.dkn.jvm.dcommon.AT3
import org.apache.lucene.search.BooleanClause
import org.apache.lucene.search.BooleanQuery
import org.apache.lucene.search.Query
import org.apache.lucene.search.TermQuery


interface MyLuQueryEval {
    fun eval(query: Query, doc: VideoSearchDocIfc): Boolean {
        return when (query) {
            is TermQuery -> {
                val tmField = query.term.field()
                val tmText = query.term.text()
                when (tmField) {
                    VideoSearchDocIfc.query_default -> AT3.unimplemented()

                    "yvid" -> (doc.yvid.id) == tmText

                    "chanid" -> doc.chanid.NN("err95246").id == tmText

                    "ypid" -> AT3.unimplemented()

                    "mdate" -> AT3.unimplemented()
                    "udate" -> AT3.unimplemented()



                    "score" -> AT3.unimplemented()

                    "todo" -> AT3.unimplemented()

                    "orderby" -> AT3.unimplemented()




                    else -> AT3.never("err28389 ${query.term.field()}")
                }


            }

            is BooleanQuery -> {
                var r: Boolean? = null

                /*
                从左到右求值

                不能混用 AND OR的两个关系。



                (ypid:xyz OR ypid:xxxx)

                (+ypid:xyz OR ypid:xxxx)

                (ypid:xyz OR ypid:xxxx)

                (ypid:xyz OR ypid:xxxx)



                 */
                LCFor@ for ((_, clause) in query.clauses().withIndex()) {
                    val coccur = clause.occur
                    val resOfSubQuery = eval(clause.query, doc)
                    when (coccur) {
                        BooleanClause.Occur.SHOULD -> {
                            r = (r ?: false) || resOfSubQuery
                            if (r) break@LCFor
                        }

                        BooleanClause.Occur.MUST -> {
                            r = (r ?: true) && resOfSubQuery
                            if (!r) break@LCFor
                        }

                        BooleanClause.Occur.MUST_NOT -> {
                            r = (r ?: true) && !resOfSubQuery
                            if (!r) break@LCFor
                        }

                        else -> AT3.unsupported("err18602 ${coccur}")
                    }
                    //continue
                }
                r ?: true
            }//BooleanQuery

            else -> {
                throw UnsupportedOperationException("err22451 Unknown query type")
            }
        }
    }
}