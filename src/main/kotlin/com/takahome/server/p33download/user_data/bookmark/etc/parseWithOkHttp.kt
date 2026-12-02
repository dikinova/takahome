package com.takahome.server.p33download.user_data.bookmark.etc

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

fun parseWithOkHttp() {
    val urlString = "https://www.example.com:8080/search?q=kotlin&page=2&tags=android&tags=jetpack#section"
    val httpUrl: HttpUrl? = urlString.toHttpUrlOrNull()

    println("Scheme: ${httpUrl?.scheme}")
    println("Host: ${httpUrl?.host}")
    println("Port: ${httpUrl?.port}")
    println("Path: ${httpUrl?.encodedPath}")
    println("Query参数: ${httpUrl?.queryParameter("q")}")
    println("多值参数: ${httpUrl?.queryParameterValues("tags")}")
    println("所有参数: ${httpUrl?.queryParameterNames}")

    // 构建URL
    val builtUrl = HttpUrl.Builder()
        .scheme("https")
        .host("api.example.com")
        .addPathSegment("users")
        .addPathSegment("123")
        .addQueryParameter("fields", "name,email")
        .addQueryParameter("page", "1")
        .build()

    println("构建的URL: $builtUrl")
}