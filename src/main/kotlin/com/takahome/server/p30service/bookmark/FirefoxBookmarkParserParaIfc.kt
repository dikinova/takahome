package com.takahome.server.p30service.bookmark

import java.io.File

interface FirefoxBookmarkParserParaIfc {

    /*
    不要使用string类型 很可能非常占用内存空间
     */
    val firefoxBookmarkFile: File?

    @Deprecated("")
    val personalWorkDir: File? get() = null


    val excludeByTags: Set<String> get() = emptySet()

    val downloadingTags: Set<String> get() = emptySet()


    val rootTitle: String? get() = null
}