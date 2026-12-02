package org.example.project.p70ui

import com.dkn.dkmp.ytb.GlobalStateKmp
import com.dkn.dkmp.ytb.IPortsConfig
import com.dkn.dkmp.ytb.IServiceUIKmp
import com.dkn.z_taka_etc1.p42etc.IGService
import com.dkn.z_taka_etc1.p42etc.MyFileService
import com.dkn.z_taka_etc1.p42etc.gbs
import com.google.inject.Guice
import com.google.inject.Injector
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import com.takahome.server.p33download.zetc.MainDownloadServerModule
import com.takahome.server.p35parser.BuildRepoCoreParaIfc

fun main_server_module_initOLD() {

    val cfg = object : BuildRepoCoreParaIfc {
        override val readonly_mode: Boolean
            get() = false
    }
    ConfigUnknownCIfc.curr = cfg

    IPortsConfig.curr = object : IPortsConfig {}
    GlobalStateKmp.curr_gs = GlobalStateKmp(IPortsConfig.curr)
    IServiceUIKmp.curr = IServiceUIKmp.build_su()

    val _injector = Guice.createInjector(MainDownloadServerModule())

    gbs = object : IGService {
        override val injector: Injector
            get() = _injector
    }
    val fileserve = gbs.fileservice

    val gs = GlobalState(
        cfg = fileserve.cfgx,
        ytbrepo = fileserve.ytb_repo_core,
        fserv = fileserve as MyFileService,
        repo = fileserve.user_repo
    )
    GlobalState.curr_gs = gs
//    val cfg = fileserve.cfg
//    val ytbrepo = fileserve.ytb_repo_core




}