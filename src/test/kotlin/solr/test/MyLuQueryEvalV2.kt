package solr.test

import com.dkn.common.acommon.NN
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.p35parser.solr.VideoSearchDocIfc
import org.apache.lucene.index.Term
import org.apache.lucene.search.BooleanClause
import org.apache.lucene.search.BooleanQuery
import org.apache.lucene.search.PhraseQuery
import org.apache.lucene.search.Query
import org.apache.lucene.search.TermQuery

//import org.apache.lucene.search.*


class BadFormatException(message: String) : Exception(message)

interface MyLuQueryEvalV2 {
    fun eval(query: Query, doc: VideoSearchDocIfc): Boolean {
        return when (query) {
            is TermQuery -> {
                val tmField = query.term.field()
                val tmText = query.term.text().trim()
                when (tmField) {

                    VideoSearchDocIfc.query_default -> AT3.unimplemented()

                    "id" -> (doc.id).contains(tmText)


                    "title" -> (doc.title).contains(tmText)

                    "note" -> (doc.note).contains(tmText)

                    "yvid" -> eval(TermQuery(Term("id", tmText)), doc)

                    "content" -> {
                        eval(TermQuery(Term("title", tmText)), doc)
                                || eval(TermQuery(Term("note", tmText)), doc)
                    }

                    "star" -> {
                        val v = tmText.toIntOrNull()
                            ?: throw BadFormatException("err52802 bad format. [star:$tmText]")
                        when {
                            v in 1..5 -> doc.score == v

                            else -> throw BadFormatException("err52802 bad format. [star:$tmText]")
                        }

                    }

                    "score" -> eval(TermQuery(Term("star", tmText)), doc)

                    "tag" -> {
                        doc.tags.contains(tmText)
                    }


                    "chanid" -> doc.chanid.NN("err95246").id == tmText

                    "ypid" -> AT3.unimplemented()

                    "mdate" -> AT3.unimplemented()
                    "udate" -> AT3.unimplemented()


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


            is PhraseQuery -> {

                val tmField = query.field.NN("err74330")
                val terms: List<Term> = query.terms.toList()

                val r = terms
                    .all { term -> eval(TermQuery(term), doc) }


                r


            }

            else -> {
                throw UnsupportedOperationException("err22451 Unknown query type")
            }
        }
    }
}