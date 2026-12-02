package com.dkn.dkmp.ytb

class GlobalStateKmp(
    val cfg: IPortsConfig,
//    val ytbrepo: YtbRepoCore,
//    val repo: UserRepoPojo,
//    val fserv: MyFileService,

) {

    companion object {
        lateinit var curr_gs: GlobalStateKmp
    }

}