package com.takahome.server.p35parser.solr

import com.dkn.jvm.ytbtool.YtbIdJava

interface VideoSearchDocIfc {

    val id:String
    val title:String

    val tags: List<String>

    val note:String get() = title

    val yvid: YtbIdJava
    val ypid: List<YtbIdJava> get() = emptyList()
    val mdate: Int get() = -1
    val udate: Int get() = -1
    val chanid: YtbIdJava? get() = null
    val score: Int get() = -1
    val todo: Boolean get() = false


    companion object {
        val query_default = "default"

    }

}