package com.takahome.server.p35parser.starter

import com.dkn.common.acommon.log_info
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.installer.InstallAppIfc.Companion.RunLevel69_InitParserOK
import com.takahome.server.main.appSetRunLevel
import com.takahome.server.p33download.AppContext
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.config.AppConfigJson.Companion.replaceEnv
import com.takahome.server.p33download.service.RepoServiceOLDImpl
import com.takahome.server.p33download.zetc.IRepoServiceOLD
import com.takahome.server.p35parser.jobs.mainParserJobs
import com.takahome.server.p35parser.meili.MeiliSearchServiceIfc
import com.takahome.server.p35parser.search.f_meili_clear_tasks_database
import com.takahome.server.p35parser.solr.*
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@ExperimentalAtomicApi
fun mainInitParser() {

    run L_InitSolrRepo@{
        val solrUrl = appPara.solr_url.replaceEnv()
        val solrCore = appPara.solr_core
        SolrRepoIfc.buildCurr(solrUrl, solrCore)

        SolrSearchServiceIfc.buildSolrSearchService(maxRows = appPara.solr_search_max_rows)

        appSetRunLevel(62)

        val solrRepo = SolrRepoIfc.curr

        solrRepo.checkInfoSolrHttpServer()?.let {
            error("err79842 check solr server bad. $it")
        }

        if (false) {
            log_info("step16687 solr init core begin")
            initSolrCore(devDeleteFirst = !app_is_prod)
        }

        solrRepo.pingSolrServer()?.let {
            appLogger.error("err14582 ping solr server bad. $it")
        }

        ATAssert(solrCoreExists(solrRepo.solrUrl, solrRepo.videoCore)) { "err22363 check solr core error." }

        appSetRunLevel(63)

        val vcnt = solrRepo.fetchVideoCount()
        ATAssert(vcnt >= 0) { "err56630" }

        if (vcnt == 0L) {
            solrRepo.addBean(svdocV2_dummy, commit = true)
            ATAssert(solrRepo.fetchVideoCount() >= 1)
            solrRepo.deleteDocsSync(sequenceOf(svdocV2_dummy.id!!))
            ATAssert(solrRepo.fetchVideoCount() == 0L)
        }

        appCtx.state.solr_videos_cnt.store(solrRepo.fetchVideoCount())

        appSetRunLevel(65)


    }


    IRepoServiceOLD.curr = RepoServiceOLDImpl()
    appCtx.repo_service_old.service_init()

    if (false) {
        f_meili_clear_tasks_database(MeiliSearchServiceIfc.curr.client)
    }

    mainParserJobs()


    appSetRunLevel(RunLevel69_InitParserOK)


}