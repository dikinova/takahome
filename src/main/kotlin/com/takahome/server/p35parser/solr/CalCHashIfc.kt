package com.takahome.server.p35parser.solr

import com.takahome.server.p35parser.search.hash_murmur3To64Bit

interface CalCHashIfc {

    var chash: Long

    fun to_json_str(): String

    fun cal_chash(): Long {
        val oldchash = this.chash
        this.chash = 0
        val hash = to_json_str().hash_murmur3To64Bit()
        this.chash = oldchash
        return hash
    }


}


