package com.takahome.server.p35parser.solr

import com.takahome.server.p30service.web.SearchServiceForUiIfc

//import com.takahome.server.p35parser.solr.test.ISearchResultBase
//import com.takahome.server.p35parser.solr.test.SearchResultV1

interface SolrSearchServiceIfc {

    fun searchV20(
        qstr: String,
        searchType: SolrSearchType = SolrSearchType.hasMetaJson
    ): SearchResultV1


    companion object {
        lateinit var curr: SolrSearchServiceIfc

    }


}


val SolrSearchServiceForUi by lazy {
    object : SearchServiceForUiIfc {
        override fun search(
            qstr: String,
            pubFlag: Boolean,
            maxRows: Int,
        ): SearchResultBaseIfc {

            val serv = SolrSearchServiceIfc.curr

            val srv2: SearchResultV1 = serv.searchV20(qstr, SolrSearchType.hasMetaJson)
            return srv2

        }

    }
}

enum class SolrSearchType {
    hasMetaJson,
}





