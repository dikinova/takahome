package com.takahome.server.p35parser.search

import kotlinx.serialization.Serializable

interface IDocKeyPojo {
    val id: String
    val chash: Long
}

@Serializable
class YtbDoc2KeyPojo(
    /*
    在doc中 这个id是不同的意义
    可能是yvid
    也可能是file full-path
     */
    override val id: String,
    override val chash: Long = 0
) : IDocKeyPojo {
    /*

     */


    companion object {

    }


}