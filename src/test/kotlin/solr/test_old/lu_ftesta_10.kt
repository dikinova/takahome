package solr.test_old

import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p35parser.solr.MeiliSearchServiceV1Ifc
//import com.takahome.server.p35parser.solr.test.IMeiliSearchServiceV1

fun lu_ftesta_10() {
    val serv = MeiliSearchServiceV1Ifc.curr


    run {
        val q = "id:neguk title:Nothing"
        val cnt = 1
        val r = serv.search_v20(q)
        ATAssert(r.videos.size == cnt)
        println(r)
    }

    run {
        val q = """ yvid:neguk id:neguk title:"Nothing Compares" """
        val cnt = 1
        val r = serv.search_v20(q)
        ATAssert(r.videos.size == cnt)
        println(r)
    }

    run {
        val q = """ title:"Nothing Compares" """
        val cnt = 1
        val r = serv.search_v20(q)
        ATAssert(r.videos.size == cnt)
        println(r)
    }

    run {
        /*
        field value两边都有空格。这些似乎并不影响查询。
         */
        val q = """ id :neguk id: negu title : " Nothing " """
        val cnt = 1
        val r = serv.search_v20(q)
        ATAssert(r.videos.size == cnt)
        println(r)
    }
}