package com.takahome.server.p35parser.meili.etc

import kotlinx.serialization.Serializable

@Serializable
class YtbPListDoc(

    val id: String,
    val title: String,

    val videos: List<String> = emptyList(),
) {
    companion object {

    }
}