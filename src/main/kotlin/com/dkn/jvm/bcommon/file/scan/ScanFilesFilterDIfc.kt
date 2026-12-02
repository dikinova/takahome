package com.dkn.jvm.bcommon.file.scan

import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.listSequence_WalkAllFilesAndDirs
import com.takahome.server.p30service.pgsql.cal_3parts_metaUuid_bytearray
import com.takahome.server.p35parser.search.hash_murmur3To64Bit
import org.slf4j.spi.LoggingEventBuilder
import java.io.File
import java.nio.file.Files.readAttributes
import java.nio.file.attribute.BasicFileAttributes


interface FileFilterSimpleBasicIfc {
    fun filter_sfi(file: File, item: SimpleFileItem): Boolean = true
}


interface ScanFilesFilterDIfc : FileFilterSimpleBasicIfc {

    val scan_dirs: List<File>

    val log: LoggingEventBuilder get() = appLogger.atDebug()

    /*
    仅仅用于记录日志使用，控制记录日志的频次。
     */
    val dev_log_base: Int get() = 10000

//    val include_directory get() = true


    fun walk_files(): Sequence<Pair<File, SimpleFileItem>> {
        return this.walk_files_simple_a()
    }


    companion object {
        fun build_simple_filter(vararg dirs: File): ScanFilesFilterDIfc {

            return object : ScanFilesFilterDIfc {
                override val scan_dirs = dirs.toList()

            }
        }
    }


}


fun ScanFilesFilterDIfc.walk_files_simple_a(): Sequence<Pair<File, SimpleFileItem>> {
    val seq = scan_dirs.asSequence()
        .map { it.listSequence_WalkAllFilesAndDirs() }
        .flatten()
        .map { file ->
            file.fetchMetadataIntoSFI()
        }
        .filter { (file, sfi) ->
            filter_sfi(file, sfi)
        }
        .mapIndexed { index, item ->
            if (index % dev_log_base == 0) {
                log.log("get file meta $index")
            }

            item
        }

    return seq


}

fun File.fetchMetadataIntoSFI(): Pair<File, SimpleFileItem> {
    val file = this

    val path = file.toPath()
    val pathstr = file.absolutePath

    val attr = readAttributes(
        path, BasicFileAttributes::class.java
    )
    val mtime = attr.lastModifiedTime().toMillis()
    val length = attr.size()

    val metaArray = SimpleFileItem.cal_3parts_metaUuid_bytearray(
        pathstr,
        mtime,
        length,
    )

    val sfi = SimpleFileItem(
        name = file.name,
        path = pathstr,
        pathhash = pathstr.hash_murmur3To64Bit(),
        metaUuid = metaArray,
        ext = file.extension,
        isNormalFile = attr.isRegularFile,
        mtime = mtime,
        length = length,
        chash = SimpleFileItem.cal_chash_simple(mtime, length),
    )

    return Pair(file, sfi)
}