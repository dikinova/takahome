package com.takahome.server.z_taka_etc3.p44jkj

import java.io.File

interface IJKJWritePara {

    val jkj_tdir: File get() = media_para.jkj_tdir

    val today_title: String get() = media_para.today_title

    val jkj_first_key: String get() = media_para.jkj_first_key

//    val second_key: String get() = jkj_first_key

    val delete_outdated_dir: Boolean get() = false

    val report_content: String? get() = null

    val jkj_生成_audioall_文件 get() = false

    val media_para: IPubJkjMediaPara

    companion object {

    }

}