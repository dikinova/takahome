package com.dkn.jvm.ytbtool

import com.dkn.dkmp.ytb.YtbUrlItem

fun String.parse_to_ytb_item(): YtbUrlItem? {
    return parseYtbItemFromStrLine(this)
}

