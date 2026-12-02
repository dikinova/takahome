package com.takahome.server.p33download.zetc

import com.google.inject.Guice


fun main_server_module_init() {

//    val cfg = object : IBuildRepoCorePara {
//        override val readonly_mode: Boolean
//            get() = false
//    }
//    IConfigUnknownC.curr = cfg
//
//    IPortsConfig.curr = object : IPortsConfig {}
//    GlobalStateKmp.curr_gs = GlobalStateKmp(IPortsConfig.curr)
//    IServiceUIKmp.curr = IServiceUIKmp.build_su()

    val _injector = Guice.createInjector(MainDownloadServerModule())

    GlobalState.injector = _injector

}