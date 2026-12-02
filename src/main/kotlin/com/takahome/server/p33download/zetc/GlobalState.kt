package com.takahome.server.p33download.zetc

import com.google.inject.Injector

class GlobalState(

    val cfg: ConfigUnknownCIfc,
//    val ytbrepo: YtbRepoBag,

//    val repo: UserRepoPojo,
//    val fserv: MyFileService,

) {

    companion object {
        lateinit var curr_gs: GlobalState

        lateinit var injector: Injector
    }

}