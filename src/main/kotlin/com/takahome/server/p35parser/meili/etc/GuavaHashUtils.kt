package com.takahome.server.p35parser.meili.etc

import com.google.common.base.Charsets
import com.google.common.hash.Hashing

object GuavaHashUtils {
    // 方案 A：如果只需要 64 位，可以对 Murmur3_128 截取前 64 位 (asLong)
    fun murmur3To64Bit(input: String): Long {
        return Hashing.murmur3_128()
            .hashString(input, Charsets.UTF_8)
            .asLong() // 直接拿到 64 位的 Long
    }
}

fun main() {
    val hash = GuavaHashUtils.murmur3To64Bit("hello world")
    println(hash)
}