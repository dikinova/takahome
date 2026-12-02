package com.takahome.server.p33download

enum class DLItemType {
    begin, ok, err,
}

data class DownloadItem(
    val yid: String, val ditype: DLItemType, val ms: Long,
    var gid: Long = -1,
    val note: String = ""
) {

    fun toSimpleStr(): String {
        return "yid:$yid ditype:$ditype ms:$ms gid:$gid note:$note"
    }
}