package com.takahome.server.p30service.pgsql.test

import com.takahome.server.p30service.pgsql.FileTreeIteratorOLD
import com.takahome.server.p30service.pgsql.MyFileTreeIterator
import java.nio.file.Path


fun main() {

    val dir = Path.of("/media/d")// java.nio.file.Path("/media/d")

    // 不跟随 symlink


    //这是现在的使用方式
    FileTreeIteratorOLD(dir).use { fti ->

        fti.asSequence().take(1)
//            .filter { (path, _) -> path.endsWith(".jpg") || path.endsWith(".png") }
            .forEach { (path, attrs) ->
                println("$path -> $attrs")

//                myjob(path, attrs)
            }

    }

    println("step51190")

    /*
    我希望将 take(5).filter{}的功能转移到MyFileTreeIterator之中。如何实现呢？
     */
    MyFileTreeIterator(dir, followLinks = true)
        .limit(11)
//        .filter { path, _ -> path.endsWith(".jpg") || path.endsWith(".png") }


        .use { fti ->

            fti.forEach { (path, attrs) ->
                println("$path -> $attrs")
            }

        }


    println("all ok")

}