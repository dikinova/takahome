package solr.test

import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p35parser.solr.SolrSearchServiceIfc

fun solr_ftesta_30() {
    val serv = SolrSearchServiceIfc.curr


    run {
        val q = listOf(
            " duration:[ 10 TO *] ",
            //要严格使用大写的 TO 否则会出错
//            " duration:[ 10 to *] ",
            " duration  :  [ 10 TO *] ",
//            " likec:[100 to *]",

            )
        val cnt = 1
        q.forEach { q ->
            val r = serv.searchV20(q)
            ATAssert(r.videos.size >= cnt) { "err74705 $q ${r.rsize}" }
            println("step90013 ${r.videos.size}")
        }
    }


    //--------------测试中文


    run {
        /*
        中文的搜索 似乎存在过于宽泛的问题。

         */
        val q = listOf(
            " 中国历史 ",
            " 北京大学历史学 ",
            " 中美关系 ",
            " 中国外交战略 ",
        )
        val cnt = 1
        q.forEach { q ->
            val r = serv.searchV20(q)
            ATAssert(r.videos.size >= cnt) { "err58774 ${r.rsize}" }
            println("step90013 ${r.videos.size}")
        }
    }

    run {


    }


}