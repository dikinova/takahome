@file:Suppress("KotlinUnreachableCode", "SimplifyBooleanWithConstants")

package com.takahome.server.p35parser.solr

import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.download.cmdRunnerDefault
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p35parser.search.hash_md5hex

import org.apache.solr.client.solrj.impl.Http2SolrClient



fun initSolrCore(devDeleteFirst: Boolean = false) {
    run {
        val solrRepo = SolrRepoIfc.curr
        val solrUrl = solrRepo.solrUrl

        val core = solrRepo.videoCore

        val scm = SolrCoreManager(solrRepo.solrClient)

        if (devDeleteFirst && solrCoreExists(solrUrl, solrRepo.videoCore)) {
            scm.deleteCore(solrRepo.videoCore)
            println("step39987 delete core end")
            ATAssert(solrCoreExists(solrUrl, solrRepo.videoCore).not()) { "err78724" }
        }

        val schemaHash = solrVideoFieldsSchema.hash_md5hex()
        val coreExists = solrCoreExists(solrUrl, solrRepo.videoCore)

        val video_cnt by lazy { SolrRepoIfc.curr.fetchVideoCount() }


        val coreSchemaHash: SolrSchemaInfo? by lazy { solrRepo.fetchSchemaInfoObj() }


        fun createCore() {

            scm.createCore(
                solrRepo.videoCore,
                "/var/solr/data/${solrRepo.videoCore}",
            )

            ATAssert(solrCoreExists(solrUrl, solrRepo.videoCore)) { "err34003" }

            run {
                /*
            关闭自动创建schema column

            curl -X POST \
            -H 'Content-Type: application/json' \
            'http://localhost:8983/solr/video/config' \
            -d '{
            "set-user-property": {
            "update.autoCreateFields": "false"
            }
            }'


            */

                val cmd = """
                
                    curl -X POST \
                      -H 'Content-Type: application/json' \
                      '$solrUrl/$core/config' \
                      -d '{
                        "set-user-property": {
                          "update.autoCreateFields": "false"
                        }
                      }'                
                
                    """.trimIndent().trim()

                cmdRunnerDefault.run_process_b(cmd = cmd)
            }

            runCatching {
                /*
            HttpJdkSolrClient
            Http2SolrClient

            */
                val solrClient = Http2SolrClient.Builder(
                    solrRepo.solrUrl
                ).build()
                //垃圾solr 重复添加会报错。
                solrAddSolrField(solrClient, solrRepo.videoCore)

            }

            run {
                //insert schema-info obj todo

                val sdoc = SolrDocV1().apply {
                    id = solrRepo.schema_info_id
                    title = schemaHash

                }
                solrRepo.addBean(sdoc, commit = true)
            }

            //检查 schema-info obj的存在 以及hash值的正确

            val sschemaobj = solrRepo.fetchSchemaInfoObj()
            ATAssert(sschemaobj != null && sschemaobj.schemaHash == schemaHash) { "err17155" }

            //record create core ok
            AT2.recordCnt(TakaServerLogEvent.v2335_Solr + "CreateCoreOk")

        }

        when {
            //这个分支还没有准备好。暂时关闭。todo
            false && coreExists &&
                    ((coreSchemaHash == null) || (coreSchemaHash!!.schemaHash != schemaHash)) -> {
                //delete core, then create core ,create field
                scm.deleteCore(core)

                createCore()

            }

            coreExists -> {
                //do nothing
            }

            !coreExists -> {
                // create core ,create field
                createCore()
            }


        }

        ATAssert(solrRepo.fetchVideoCount() >= 1) { "err13398" }
    }
}