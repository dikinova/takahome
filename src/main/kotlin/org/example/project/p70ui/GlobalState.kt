package org.example.project.p70ui

import com.dkn.z_taka_etc1.p42etc.MyFileService
import com.dkn.z_taka_etc1.p42etc.UserRepoPojo
import com.dkn.z_taka_etc1.p42etc.YtbRepoBag
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc

class GlobalState(
    val cfg: ConfigUnknownCIfc,
    val ytbrepo: YtbRepoBag,
    val repo: UserRepoPojo,
    val fserv: MyFileService,

    ) {

    companion object {
        lateinit var curr_gs: GlobalState
    }

}