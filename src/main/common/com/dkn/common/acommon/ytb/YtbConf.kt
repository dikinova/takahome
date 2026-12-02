package com.dkn.common.acommon.ytb


object YtbConf {


    val IdPrefix_vcode_ytbid = "ytbid"
    val IdPrefix_short_ytbih = "ytbih"
    val IdPrefix_list_ytbip = "ytbip"

    val IdPrefixList = listOf(IdPrefix_vcode_ytbid, IdPrefix_short_ytbih, IdPrefix_list_ytbip)

}

fun String.to_yid_original(): String {
    return this.replace("+", "_")
}

fun String.to_yid_encoded(): String {
    return this.replace("_", "+")
}


fun String.is_yid_original(): Boolean {
    return !this.contains(".") && this == this.to_yid_original()
}