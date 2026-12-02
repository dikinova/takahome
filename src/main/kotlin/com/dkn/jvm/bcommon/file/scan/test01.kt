package com.dkn.jvm.bcommon.file.scan

fun main() {

    fun fa(): Sequence<Int> {
        var sa = listOf(1, 2, 3, 4, 5).asSequence()
        val sb = listOf(1, 2).asSequence()
        var good = false

        sa = sa.map {
            if (it > 3) {
                good = true
            }
            it
        }

        if (good) {
            return sa
        } else {
            return sb
        }
    }
    println(fa().toList())

}