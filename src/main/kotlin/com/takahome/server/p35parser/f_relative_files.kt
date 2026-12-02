package com.takahome.server.p35parser

import java.io.File

fun f_relative_files(dir: File, root: File): Sequence<File> = sequence {
    assert(dir.isDirectory) { "err77296" }
    when {
        dir == root -> {
            return@sequence
        }
//        dir.parentFile == root -> {
//            yield(dir)
//        }

        else -> {
            yieldAll(f_relative_files(dir.parentFile, root))
            yield(dir)
        }
    }
}


