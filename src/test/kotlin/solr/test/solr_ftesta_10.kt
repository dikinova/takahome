package solr.test

import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p35parser.solr.SolrSearchServiceIfc

fun solr_ftesta_10() {

    val serv = SolrSearchServiceIfc.curr


    run {
        val q = listOf(
            "id:*neguk*",
//            "id: *neguk*",
            "id    :    *neguk*",
            "id    :    *neguk*  AND  id    :    *neguk* ",
            "id :*neguk*",
            "(id:*neguk*) AND (id:*neguk*)",
            "(id:*neguk*) AND (title:Nothing)",
            "(id:*neguk*) AND (title:Nothing)",
            "id:*neguk* AND title:Nothing",
            //已经将缺省逻辑关系改成AND关系
            "id:*neguk* title:Nothing",
            //测试语法。空格似乎不会影响解析结果。
            //改用 edismax之后 就不再兼容这种查询形式? 也许从语法上 很容易将Nothing识别错误？
//            "id:  *neguk*  title:  Nothing",
            "id : *neguk* title    : Nothing",
        )
        val cnt = 1
        q.forEach { q ->
            val r = serv.searchV20(q)
            ATAssert(r.videos.size == cnt) { "err22217 $q ${r.rsize}" }
            println(r)
        }

    }

    run {
        val q = listOf(
            """ title:"Nothing Compares" """,
//            """ title: "Nothing Compares" """,
            """ title  :"Nothing Compares" """,
            """ title  :"nothing compares" """,//搜索文本的大小写是没有影响的
            """ title  :   "Nothing Compares" """,
            """ id:*neguk* title:"Nothing Compares" """,
            """ id    :*neguk* title   :"Nothing Compares" """,
            """ id    :  *neguk* title   :  "Nothing Compares" """,
        )
        val cnt = 1
        q.forEach { q ->
            val r = serv.searchV20(q)
            ATAssert(r.videos.size == cnt) { "err62399 $q ${r.rsize}" }
            println(r)
        }
    }


    run {
        /*
        field value两边都有空格。这些似乎并不影响查询。
        后来 修改参数之后 不再支持两边空格的情况 仅仅支持 field两边空格的情况。
         */
        val q = """ id :   *neguk* id:*negu* title:" Nothing " """
        val cnt = 1
        val r = serv.searchV20(q)
        ATAssert(r.videos.size == cnt)
        println(r)
    }


}