package com.dkn.z_taka_etc1.p42etc

import com.takahome.server.jcommon.UserResItemJava

class UserRepoPojo(
    var version: String = "0.01",
    var ctime: Long = 0L,
    var ctime_str: String = "",
) {


    var item_root: UserResItemJava = UserResItemJava.root_dummy


}