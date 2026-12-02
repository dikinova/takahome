package com.takahome.server.z_taka_etc3.deprecated

import com.dkn.jvm.ccommon.mybeep
import kotlin.concurrent.thread

fun f_app_main() {

    thread {
        mybeep()

    }

    return

//    embeddedServer(Netty, port = SERVER_PORT, host = "0.0.0.0", module = Application::module)
//        .start(wait = true)
}