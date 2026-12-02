package com.dkn.jvm.ccommon.etc

import com.dkn.jvm.bcommon.log2_debug
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor

object GetClipboard {
    @Throws(Exception::class)
    fun gettext(): String {
        try {
            val data = Toolkit.getDefaultToolkit()
                .systemClipboard.getData(DataFlavor.stringFlavor) as String?
            return data ?: ""
        } catch (e: Exception) {
            log2_debug(e)
            return ""

        }

    }
}
