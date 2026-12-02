package com.takahome.server.p33download.user_data.parser

import com.dkn.common.acommon.splitLinesSimple2025aTextPreprocessor
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.takahome.server.p33download.PListLine
import java.io.File


fun plist_parse_line(ln: String): PListLine? {

    val item = parseYtbItemFromStrLine(ln) ?: return null
    item.ytbip!!
    assert(item.ytbip.isNotEmpty())

    return PListLine(ypid = item.ytbip)
}

fun parse_PListMD_file(
    file: File,
    exclusive_ypid: Set<String> = emptySet(),
    limit: Int = Int.MAX_VALUE,
): List<PListLine> {
    return file.readText()// load_resfile_as_str(fname)
        .splitLinesSimple2025aTextPreprocessor()
        .mapNotNull { plist_parse_line(it) }
        .distinctBy { it.ypid }
        .filter { it.ypid !in exclusive_ypid }
        .take(limit)
}