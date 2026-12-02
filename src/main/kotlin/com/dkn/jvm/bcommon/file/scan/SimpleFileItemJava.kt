package com.dkn.jvm.bcommon.file.scan

import com.dkn.dkmp.etc.SimpleFileItem
import com.takahome.server.p30service.pgsql.cal_3parts_metaUuid_bytearray
import kotlinx.serialization.Serializable
import java.io.File
import kotlinx.serialization.Transient as KsTransient

/*

 */

@Serializable
class SimpleFileItemJava(
    val name: String = "",
    val idx: Int = -1,
    val length: Long = -1,

    /*
    full path
     */
    val path: String = "",

    /*
    ext中没有点号
     */
    val ext: String? = null,
    val isNormalFile: Boolean = false,
    val mtime: Long = -1,
//    val isDir: Boolean = false,
) : java.io.Serializable {

    /*
    这个字段是必须要进入json序列化的。因为缓存文件中可能保存这个字段。
     */
    var file_ctt: ByteArray? = null

    @KsTransient
    val isDir get() = !isNormalFile

    @KsTransient
    var root_dir: File? = null

//    -----------------------------------------------------------

    @KsTransient
    val ext_lowercase: String? get() = ext?.lowercase()//?.also { !it.contains(".") }


    @KsTransient
    val file: File by lazy { File(path) }

    override fun hashCode(): Int {
        return file.hashCode()
    }

    override fun equals(other: Any?): Boolean {
        val o = other as SimpleFileItemJava
        return file.equals(o.file)
    }

    override fun toString(): String {
//        return "sfi:${file}"
        return "${file}"
    }

    fun ext_lastn(n: Int = 1) {
//        ??
        assert(n >= 1)
        name.split(".")
    }


    fun toSFI(): SimpleFileItem {
        /*

         */
        val sfij = this
        val t = SimpleFileItem(
            metaUuid = SimpleFileItem.cal_3parts_metaUuid_bytearray(sfij.path, sfij.mtime, sfij.length),
            chash = SimpleFileItem.cal_chash_simple(sfij.mtime, sfij.length),

            name = sfij.name,
            path = sfij.path,
            ext = sfij.ext,
            isNormalFile = sfij.isNormalFile,
            mtime = sfij.mtime,
            length = sfij.length,

            )

        return t


    }


    companion object {
        fun check_ext(ext: String) {
            assert(ext.isNotEmpty() && !ext.contains("."))
        }


        fun to_simple_line(sfi: SimpleFileItemJava): String {

            assert(listOf(sfi.name, sfi.path, sfi.ext).all { p ->
                val bc = ";=".toSet()
                bc.all { c -> c !in (p ?: "") }
            }) { "err14325" }

            fun tostr(sfi: SimpleFileItemJava): String {
                /*
                    val name: String,
    val idx: Int,
    val length: Long,
    val path: String,
    val ext: String? = null,//ext中应该是没有dot符号的。
    val isNormalFile: Boolean,
    val mtime: Long,//    epoch ms
    val isDir: Boolean,
                 */
                val ps = sfi.run {
                    listOf(
                        "name" to name,
                        "idx" to idx,
                        "length" to length,
                        "path" to path,
                        "ext" to ext,
                        "isNormalFile" to isNormalFile,
                        "mtime" to mtime,
                        "isDir" to isDir,
                    )
                }

                val m = ps.asSequence()
                    .map { Pair(it.first, it.second?.toString() ?: "") }
                    .map { (k, v) -> "$k=$v" }
                    .joinToString(separator = ";")

                return m

            }
            return tostr(sfi)
        }

        fun from_simple_line(ln: String): SimpleFileItemJava {
            val m: Map<String, String> = ln.trim()
                .split(";")
                .asSequence()
                .map { e ->
                    val r = e.split("=", limit = 2)
                    assert(r.size == 2)
                    r[0] to r[1]
                }
                .toMap()
            /*
                                val name: String,
                val idx: Int,
                val length: Long,
                val path: String,
                val ext: String? = null,//ext中应该是没有dot符号的。
                val isNormalFile: Boolean,
                val mtime: Long,//    epoch ms
                val isDir: Boolean,
             */
            val r = SimpleFileItemJava(
                name = m["name"]!!,
                idx = m["idx"]!!.toInt(),
                length = m["length"]!!.toLong(),
                path = m["path"]!!,
                ext = m["ext"],
                isNormalFile = m["isNormalFile"]!!.toBoolean(),
                mtime = m["mtime"]!!.toLong(),
//                isDir = m["isDir"]!!.toBoolean(),
            )

            return r
        }


    }

}