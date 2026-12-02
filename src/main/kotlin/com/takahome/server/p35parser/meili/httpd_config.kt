package com.takahome.server.p35parser.meili

import com.dkn.jvm.ytbtool.YtbIdJava
import com.takahome.server.p35parser.ytbid_findLeftmostAndRightmostMatches_lower
import java.net.URLEncoder
import java.nio.charset.StandardCharsets


val httpd_url_pre="http://192.168.0.142:8090"


fun httpd_url_mp4_demo(yvid: YtbIdJava): String {
    /*
    http://192.168.0.142:8090/z_all_videos/ad/%5b5aPTqFHl8D4%5d/%5b5aPTqFHl8D4%5d.mp4

    http://192.168.0.142:8090/z_all_videos/ad/%5b5aPTqFHl8D4%5d/%5b5aPTqFHl8D4%5d.mp4

    http://192.168.0.142:8090/z_all_videos/ad/[5aPTqFHl8D4%]/[5aPTqFHl8D4].mp4



     */
//    """${httpd_url_pre}/z_all_videos/"""

    // 进行 URL 编码
    val escaped: String = URLEncoder.encode("[${yvid.id}]", StandardCharsets.UTF_8)

    val (a, b) = ytbid_findLeftmostAndRightmostMatches_lower(yvid.id)

    return """${httpd_url_pre}/z_all_videos/$a$b/$escaped/$escaped.mp4""".trimIndent()

}

