package com.dkn.jvm.bcommon.etc

import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.io.IOException

object LineCountBuffered {
    @Throws(IOException::class)
    @JvmStatic
    fun main(args: Array<String>) {

        val f = File("abc")


        var count: Long = file_count_lines(f)

        println("行数: " + count)

    }
}

fun file_count_lines(f: File): Long {
    var count: Long = 0
    BufferedReader(FileReader(f)).use { reader ->
        while (reader.readLine() != null) {
            count++
        }
    }
    return count
}
