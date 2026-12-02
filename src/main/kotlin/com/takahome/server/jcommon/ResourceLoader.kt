package com.takahome.server.jcommon

fun loadResourceAsStr(path: String): String {
    val text = Thread.currentThread()
        .contextClassLoader
//        .getResourceAsStream("config/test.txt")
        .getResourceAsStream(path)
        ?.bufferedReader(Charsets.UTF_8)
        ?.use { it.readText() }
        ?: error("err96863 Resource not found: $path")
    return text
}

