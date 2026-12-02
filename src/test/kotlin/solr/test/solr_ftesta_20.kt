package solr.test

import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p35parser.solr.SolrSearchServiceIfc

fun solr_ftesta_20() {
    val serv = SolrSearchServiceIfc.curr


    run {
        val q = " id:*3RHUB* star:3 star:3 star:03 star:0003 "
        val cnt = 1
        val r = serv.searchV20(q)
        ATAssert(r.videos.size == cnt)
        println(r)
    }

    run {
        val q = listOf(
            " tag:L-388 ",
//            " tag:l-388 ",
            " tag:L-388 ",
            " tag:L-388 ",
            " tag:L-388 ",
        )
        val cnt = 1
        q.forEach { q ->

            val r = serv.searchV20(q)
            ATAssert(r.videos.size >= cnt) { "err85059 $q ${r.rsize}" }
            println("step55137 ${r.videos.size}")
        }

    }

    run {
        val q = " tag:L-388 star:4 "
        val cnt = 1
        val r = serv.searchV20(q)
        ATAssert(r.videos.size >= cnt)
        println("step90013 ${r.videos.size}")
    }

    run {
        val q = listOf(
            " tag:L-388 OR star:4 ",
            // edismax 这种parser似乎不支持 ||这种符号
//            " tag:L-388 || star:4 ",
//            " tag:L-388 || star:4 || star:5 ",
            " tag:L-388 OR star:4 OR star:5 ",//必须使用大写字母 小写or是不行的
        )
        val cnt = 1
        q.forEach { q ->
            val r = serv.searchV20(q)
            ATAssert(r.videos.size >= cnt) { "err38807 ${r.videos.size}" }
            println("step90013 ${r.videos.size}")
        }
    }

    run {
        val q = listOf(
            " (tag:L-388 AND star:4) OR star:5 ",
            " tag:L-388 AND (star:4 OR star:5) ",//必须使用大写字母 小写or是不行的
        )
        val cnt = 1
        q.forEach { q ->
            val r = serv.searchV20(q)
            ATAssert(r.videos.size >= cnt)
            println("step90013 ${r.videos.size}")
        }
    }

    run {
        val q = listOf(
            " (tag:L-388 AND star:4) && NOT star:5 ",
            " NOT tag:L-388 AND (star:4 OR star:5) ",
        )
        val cnt = 1
        q.forEach { q ->
            val r = serv.searchV20(q)
            ATAssert(r.videos.size >= cnt)
            println("step90013 ${r.videos.size}")
        }
    }

    run {
        val q = listOf(
            " NOT star:4 AND NOT star:5 AND (star:4 OR star:5) ",
        )
        val cnt = 0
        q.forEach { q ->
            val r = serv.searchV20(q)
            ATAssert(r.videos.size == cnt)
            println("step90013 ${r.videos.size}")
        }
    }

    if (false) {
        //content暂时没有用到
        val q = """ content : Nothing OR content:" SHEET MUSIC is Available " OR title:莎士比亞 """
        val cnt = 3
        val r = serv.searchV20(q)
        ATAssert(r.videos.size >= cnt)
        println("step55137 ${r.videos.size}")

    }

    //---------------测试 缺省字段

    run {
        val q = """ Nothing OR " SHEET MUSIC is Available " OR 莎士比亞 """
        val cnt = 3
        val r = serv.searchV20(q)
        ATAssert(r.videos.size >= cnt)
        println("step55137 ${r.videos.size}")

    }


}