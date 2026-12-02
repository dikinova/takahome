package com.dkn.dkmp.ytb

import com.dkn.dkmp.etc.IHasNMaxProperty

interface IPortsConfig : IHasNMaxProperty {


    val appversion_ get() = "2313"

    val server_port_javalin get() = 8091

    val http_client_auto_new_client get() = false

    val server_port_ktor get() = 8093


    companion object {
        lateinit var curr: IPortsConfig
    }


}