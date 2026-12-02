package com.takahome.server.p35parser.meili


interface MeiliParaIfc {
    val meili_host_url: String get() = "http://192.168.0.142:7700"
    val meili_host_apikey: String get() = "hellomeili"

}

object MyMeiliCtt : MeiliParaIfc {
}

