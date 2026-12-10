package solr.test

import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.jvm.bcommon.assure_dir_exists
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.dcommon.listFilesAsSequence
import com.takahome.server.p35parser.search.YtbVideoDoc
import com.takahome.server.p35parser.solr.MeiliSearchServiceV1Ifc
import com.takahome.server.p35parser.solr.SearchResult
import com.takahome.server.p35parser.solr.getLuceneQuery20

fun test_qparser100() {


    val dirpath = "/media/f/UDIKIB/takahome/zetc/demo_vdoc".toFile().assure_dir_exists()

    fun vdocseq() = dirpath.listFilesAsSequence()
        .filter { it.name.endsWith(".json") }
        .map { ktx_json_oneline.decodeFromString(YtbVideoDoc.Companion.serializer(), it.readText()) }


    MeiliSearchServiceV1Ifc.build_meili_demo(vdocseq())


    println("all ok")


}


fun MeiliSearchServiceV1Ifc.Companion.build_meili_demo(seq: Sequence<YtbVideoDoc>): MeiliSearchServiceV1Ifc {

    val docs = seq.toList()

    docs.asSequence().filter { it.score > 0 }
        .take(5)
        .forEach { println("step91240 id:${it.id} ${it.score}") }


    val eval = object : MyLuQueryEvalV2 {}
    val r = object : MeiliSearchServiceV1Ifc {
        override fun search_v20(q: String): SearchResult {

            val qr = getLuceneQuery20(q.trim())

            val luq = qr.lucQuery

            fun fseqa() = docs.asSequence()
                .filter { vdoc ->
                    eval.eval(luq, vdoc)
                }

            val vs = fseqa().toList()

            val sr = SearchResult(
                q = q,
                query = luq,
                videos = vs
            )
            return sr


        }

    }
    curr = r
    return r
}