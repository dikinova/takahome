package com.dkn.z_taka_etc1.p80ui_kmp.etc

import io.ktor.http.*

fun faa() {

    val url = Url("https://example.com:8080/path/to/page?user=123#fragment")

    println(url.host)      // example.com
    println(url.port)      // 8080
    println(url.parameters["user"]) // 123
}


fun main() {
    faa()

}