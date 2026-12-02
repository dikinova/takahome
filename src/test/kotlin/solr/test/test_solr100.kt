package solr.test

import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.jvm.bcommon.assure_dir_exists
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.bcommon.wrapAsList
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsSequence
import com.takahome.server.p35parser.search.YtbVideoDoc
//import com.takahome.p235parser.solr.*
import com.takahome.server.p35parser.solr.SolrDocV1
import com.takahome.server.p35parser.solr.SolrRepoIfc
import com.takahome.server.p35parser.solr.SolrSearchServiceIfc
import com.takahome.server.p35parser.solr.buildSolrSearchService
import com.takahome.server.p35parser.solr.initSolrCore
import com.takahome.server.p35parser.solr.svdocV2_dummy

fun test_solr100() {

    val solr_url = "http://localhost:8983/solr"
    SolrRepoIfc.buildCurr(solr_url, "taka_video")
    SolrSearchServiceIfc.buildSolrSearchService(maxRows = 333)

    initSolrCore(devDeleteFirst = true)

    val repo = SolrRepoIfc.curr
    run {

        repo.delete_all_video()
        ATAssert(repo.fetchVideoCount() == 0L)

        repo.addDocsSync(svdocV2_dummy.wrapAsList())

//        repo.addBean(svdocV2_dummy, commit = true)
        ATAssert(repo.fetchVideoCount() >= 1)

        repo.delete_all_video()
        ATAssert(repo.fetchVideoCount() == 0L)


    }


    val dirpath = "/media/f/UDIKIB/takahome/zetc/demo_vdoc".toFile().assure_dir_exists()

    fun vdocseq() = dirpath.listFilesAsSequence()
        .filter { it.name.endsWith(".json") }
        .map { ktx_json_oneline.decodeFromString(YtbVideoDoc.Companion.serializer(), it.readText()) }

    vdocseq().forEach { vdoc: YtbVideoDoc ->

        val vd = SolrDocV1().apply {
            id = vdoc.id
            title = vdoc.ytb_info_json.fulltitle
            note = vdoc.ytb_info_json.description
            star = vdoc.star
            tag = if (vdoc.tags.isEmpty()) null else vdoc.tags
            content = "${this.title} ${this.note}"

            duration = vdoc.ytb_info_json.duration.toInt() / 60

            likec = vdoc.ytb_info_json.like_count//.toInt()

            //score

            //chan

            //chanid

            //dd

            //ud

        }
        println("step80389 tag: ${vd.tag}")
        repo.addBean(vd)
    }
    repo.commit_video()
    ATAssert(repo.fetchVideoCount() > 0)


    solr_ftesta_10()

    solr_ftesta_20()
    solr_ftesta_30()


    println("all ok")


}


fun fmanager() {

    val url = "http://localhost:8983/solr/video_v2/schema"

    val body = """
{
  "add-field": {
    "name": "likec",
    "type": "plong",
    "indexed": true,
    "stored": true,
    "docValues": true,
    "multiValued": false
  }
}
""".trimIndent()


}


/*

docker exec -it mysolr printenv SOLR_HOME
docker exec -it mysolr ls -la /var/solr/data/configsets/



 */

