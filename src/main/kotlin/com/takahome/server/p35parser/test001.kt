@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p35parser

import com.dkn.common.acommon.EStartLevel
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.log_info
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.file.DkFileUtils
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.file.scan.myLineSequence
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.parse_yid_from_filename_by_最后一个正则匹配区域
import com.github.houbb.heaven.util.util.RandomUtil
import okhttp3.internal.closeQuietly
import org.apache.commons.io.FileUtils
import java.io.File
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.fetchAndIncrement

fun File.isNormalFileByExtExists(): Boolean {
    /*
    此处对ext进行严格的定义 而不是常用的宽泛的定义
    这种定义是针对ytb应用专门设计的
    .开头
    后续是[a-zA-Z]
    后续是 [a-zA-Z0-9]{1,15}

    todo

    description
     */
    AT3.unimplemented()
    return this.nameWithoutExtension != this.name
}

private fun faaaaaa_edit_videodir() {
    run {

        val ddir = File("/home/dkadmin/tmpc/20260403/")
        val sfis: List<SimpleFileItemJava> = f_load_alljsln_from_t110(ddir).toList()

        if (false) {
            f_touch_repo_all(sfis.asSequence())
            AT3.never()
        }

        val allbag = ytb_read_repo_core_parser_2025B(object : BuildRepoCoreParaIfc {
            override val run_level: EStartLevel
                get() = EStartLevel.level100_fast
            override val readonly_mode: Boolean
                get() = true
        }, all_sfis = sfis)


        run {
            val dp_files_map = allbag.cc目录DP.associateBy { it.file }
            val allfs_by_parent = allbag.cc文件FA
                .groupBy { it.file.parentFile }
                .mapValues { (k, v) -> v.map { it.file } }

            val mp4InDP = allbag.cc文件FAmp4.asSequence()
                .filter { it.file.parentFile in dp_files_map.keys }
                .sortedBy { it.file.path }
                .toList()


            fun f_mp4_group(mp4: File, allfs_by_parent: Map<File, List<File>>): List<File> {
                /*
                返回的结果中包括这个mp4文件本身
                 */

                val yvid = parse_yid_from_filename_by_最后一个正则匹配区域(mp4.name)!!.yvid

                return allfs_by_parent[mp4.parentFile]!!.filter {
                    parse_yid_from_filename_by_最后一个正则匹配区域(it.name)?.id == yvid
                }

            }

            fun File.repoName(): String {
                /*
                /ta/down/repo/xxxx/abc/xxx
                 */
                return this.path.split("/").let {
                    assert(it[1] == "takahome") { "err51884 $it" }
                    it[4]
                }
            }


            val outm: Map<File, List<File>> = mp4InDP.asSequence()
                .map { it.file to f_mp4_group(it.file, allfs_by_parent) }
                .onEach { (k, v) ->
                    //断言每个集合中只有一个mp4文件
                    assert(v.filter { it.name.endsWith(ext_mp4) }.size == 1) { "err72184 " }
                    assert(v.size >= 7) {
                        "err70062 $v"
                    }

                }.toMap()

            val rid = AtomicLong(87654)

            fun rrnd() = RandomUtil.random(1000, 8000)

            val cmds = mutableListOf<String>()
            var lnidx = AtomicLong(0)

            val allcnt = outm.map { (k, v) -> v.size }.sum()

            outm.forEach { (k, v) ->
                /*





                 */
                val yvid_encoded = parse_yid_from_filename_by_最后一个正则匹配区域(k.name)!!.to_encoded()
                val dirname = "ct-2026-04-01_r-${rid}${rrnd()}_ok-yes_ytbid-${yvid_encoded}"

                val reponame = k.repoName()
                val newdir = File("/takahome/download/repo/$reponame/data2026/$dirname")
                //.makedirs_if_not_exists()
                log_info("step26089 ${k.parentFile} to $newdir")
                v.forEach { ele ->
                    val nfile = File(newdir, ele.name)
//                    ele.renameTo(nfile)
//                    ele.copyTo(nfile, true)
                    cmds.add(""" mkdir -p "${newdir}" """.trim())
                    cmds.add(""" mv -n "${ele}" "${nfile}" """.trim())
                    cmds.add(""" echo ${lnidx.fetchAndIncrement()} all:$allcnt """.trim())
                }
            }

            /*
            然后整理 ytdip的目录 都全部移动到目标目录中
             */
            var idx = 0
            var size = 0
            outm.map { (k, v) -> k.parentFile }.distinct()
                .also { it.map { it.name }.assureUnique(); size = it.size }
                .forEach { pdir ->
                    val reponame = pdir.repoName()
                    val newdir = File("/takahome/download/repo/$reponame/data2026/${pdir.name}")

                    cmds.add(""" mv -n "${pdir}" "${newdir}" """.trim())
                    cmds.add(""" echo mv pdir ${idx.also { idx += 1 }} all:$size """.trim())

                }

            val tfile = "/takahome/download/mvfiles.txt".toFile()
            tfile.deleteIgnoreError()
            cmds.asSequence().writeToFile(tfile)

            log_info("step62453 generate file $tfile")

            AT3.do_nothing()
        }




        println("all ok")

    }
}

fun <T> List<T>.assureUnique(): List<T> {
    assert(this.distinct().size == this.size) { "err15036" }
    return this
}

fun Sequence<String>.writeToFile(vararg fs: File) {
    fs.forEach { f -> f.parentFile.mkdirs(); f.deleteIgnoreError() }
    val bws = fs.map { it.bufferedWriter(Charsets.UTF_8) }

    try {
        this.forEach { ln ->
            bws.forEach { wr ->
                wr.write(ln)
                wr.write("\n")
            }
        }
    } finally {
        bws.forEach { it.closeQuietly() }
    }
}


fun f_touch_repo_all(sfis: Sequence<SimpleFileItemJava>, prefix: String = "") {
    /*
    这个touch函数是做什么？为什么要这么做？

     */
    val save_dir = File("/takahome/download/work/save")
    val repo_dir = File("/takahome/download/repo")
    ATAssert(save_dir.listFilesAsList().isEmpty()) { "err40768" }
    ATAssert(repo_dir.listFilesAsList().isEmpty()) { "err18306" }
    if (false) {
        DkFileUtils.cleanDirectory(File("/takahome/download/work/save"))
        DkFileUtils.cleanDirectory(File("/takahome/download/repo"))
    }
    val cfs: Sequence<SimpleFileItemJava> = sfis//.map { CreateFile(path = it.path) }
    cfs.toList()
        .take(Int.MAX_VALUE)
        .forEachIndexed { index, cf ->
            ATAssert(cf.path.startsWith("/takahome/download/")) { "err26659 ${cf.path}" }
            val tf = File(prefix + cf.path)
            log_info("step64552 $index $tf")
            when {
                cf.isNormalFile -> {
                    tf.parentFile.makedirsIfNotExist()
                    if (cf.file_ctt == null) {
                        FileUtils.touch(tf)
                    } else {
                        tf.writeBytes(cf.file_ctt!!)
                    }
                }

                else -> {
                    tf.makedirsIfNotExist()
                }
            }


        }
}

fun f_load_alljsln_from_t110(ddir: File): Sequence<SimpleFileItemJava> {
    /*
    生成脚本
    将所有mp4文件都放在单独的目录内
     */
    val sfis = ddir.listFilesAsList()
        .asSequence()
        .filter { it.name.endsWith("jsln") }
        .flatMap { file ->
            myLineSequence(file).mapNotNull { ln ->
                if (ln.trim().isEmpty()) {
                    return@mapNotNull null
                }
                ktx_json_oneline.decodeFromString<SimpleFileItemJava>(ln)
            }
        }

    return sfis
//    val od = sfis.filter { it.isNormalFile && it.name.endsWith(ext_mp4) }
//        .groupBy { it.file.parentFile }
//        .filter { (k, v) -> v.size > 1 }
//    println("end")
}

fun String.asFilenameParse最后正则匹配(): YtbIdJava? = parse_yid_from_filename_by_最后一个正则匹配区域(this)

//
//这个函数存在严重问题吧，如果sequence提前废弃，那么thread永远不会停止？
//fun fccc(dir: Path): Sequence<Pair<Path, BasicFileAttributes>> = sequence {
//    val queue = LinkedBlockingQueue<Pair<Path, BasicFileAttributes>>()
//    val end = Any()
//
//    val thread = Thread {
//        Files.walkFileTree(
//            dir,
//            object : SimpleFileVisitor<Path>() {
//
//                override fun visitFile(
//                    file: Path,
//                    attrs: BasicFileAttributes
//                ): FileVisitResult {
//                    queue.put(file to attrs)
//                    return FileVisitResult.CONTINUE
//                }
//            }
//        )
//
//        queue.put(end as Pair<Path, BasicFileAttributes>)
//    }
//
//    thread.start()
//
//    while (true) {
//        val item = queue.take()
//
//        if (item === end) {
//            break
//        }
//
//        yield(item)
//    }
//}

/*


读取缓存文件数据（删除file-ctt数组内容）
    形成map

哪些保留不变？
    mtime没有变化

    seq中it
        it in map
        it.mtime = map[it].mtime

哪些需要添加 或者 更新？
    是否需要添加file-ctt？

    利用已经生成的缓存文件，生成新的缓存文件。
    再删除旧的缓存文件。
        缓存文件，通过特定名称前缀匹配即可。用mtime读取最新的即可。

        或者 首先将缓存文件移动到tmp目录下 然后读取即可。最后删除。



哪些删除？

    map之中的元素，不在保留不变 也不在 添加或者更新 列表之中的。 就需要删除。

    seq中it
    it




最后生成一个打包文件。


是否应该启用sqlite来完成这个事情？
    后续再考虑。首先完成 生成视频网站的任务。


build一个image
做这个事情
    底层代码是一个版本。
    只是运行和启动方式不同。





 */




