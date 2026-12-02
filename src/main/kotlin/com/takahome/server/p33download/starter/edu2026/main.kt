package com.takahome.server.p33download.starter.edu2026


fun main(vararg args: String) {

    val jstr =file_edu2026_hocon.readText()

    val edu2026 = parse_edu2026_hocon()// dkn_json.decodeFromString<Edu2026Data>(file_edu2026_path.readText())

//    val edu = dkn_json.decodeFromString<Edu2026Data>(jstr)

    println(edu2026)

}