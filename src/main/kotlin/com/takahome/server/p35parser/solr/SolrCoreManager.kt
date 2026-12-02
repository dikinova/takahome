package com.takahome.server.p35parser.solr

import com.dkn.jvm.bcommon.thread_sleep
import org.apache.solr.client.solrj.SolrClient
import org.apache.solr.client.solrj.request.CoreAdminRequest
import kotlin.time.Duration.Companion.seconds

class SolrCoreManager(
    private val solrClient: SolrClient
) {
    fun createCore(name: String, instanceDir: String) {

        val request = CoreAdminRequest.Create().apply {
            setCoreName(name)
            setInstanceDir(instanceDir)
//            setConfigSet("/opt/solr/server/solr/configsets/_default")
            setConfigSet("_default")
        }

        val response = request.process(solrClient)
        if (false)
            println(response)

        thread_sleep(1.seconds)

    }

    private fun deleteCoreOLD(name: String) {
        runCatching {
            CoreAdminRequest.unloadCore(
                name,
                true,
                true,
//            true,
                solrClient
            )
            thread_sleep(3.seconds)
        }

    }

    fun deleteCore(name: String) {
        val request = CoreAdminRequest.Unload(true)
        request.setCoreName(name)
        request.isDeleteDataDir = true
        request.isDeleteInstanceDir = true
        val response = request.process(solrClient)
        if (false) {
            println(response)
        }
    }
}