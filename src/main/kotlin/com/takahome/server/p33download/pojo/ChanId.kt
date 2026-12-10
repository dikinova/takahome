package com.takahome.server.p33download.pojo

import com.dkn.jvm.dcommon.ATAssert

//@JvmInline
data class ChanId(val id: String) {
    init {
        ATAssert(id.startsWith("UC"))
    }

    companion object {
        fun String.toChanId(): ChanId = ChanId(this)
//            if(this.startsWith("UC")) ChanId(this) else null
    }
}