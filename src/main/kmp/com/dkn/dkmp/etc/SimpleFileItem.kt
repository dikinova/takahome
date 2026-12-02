package com.dkn.dkmp.etc

import com.takahome.server.p35parser.search.hash_murmur3To64Bit
import kotlinx.serialization.Serializable


@Serializable
open class SimpleFileItem(
    val id: Long = -1,
    // cal chash, include mtime,length
    val chash: Long = -1,
    open val name: String = "",
    open val idx: Int = -1,
    open val path: String = "",
    open val pathhash: Long = path.hash_murmur3To64Bit(),
    open val metaUuid: ByteArray = ByteArray(0),
    open val ext: String? = null, // 约定不带 dot
    open val isNormalFile: Boolean = false,
    open val mtime: Long = -1,    // epoch ms
    open val length: Long = -1,
    open var ctthash: ByteArray? = null,
) {

    var repotype: String? = null

    var ytb_ytbid: String? = null

    val isDir: Boolean get() = !isNormalFile

    val ext_lowercase: String? = ext?.lowercase()

    //    必要时 可以用来保存文件内容
    var file_ctt: ByteArray? = null


    companion object {
        inline fun cal_chash_simple(mtime: Long, length: Long): Long {
            return hash2_fmix64(mtime, length)

        }


    }


}


//fun cal_chash_simple(): Long {
////    val jstr = "${mtime}--++--${length}".hash_murmur3To64Bit()
//    return hash2_fmix64(mtime,length)
//
//
//}


fun fmix64(k0: Long): Long {
    /*
    不过如果你是用它做数据库中的 Long hash、分桶、快速比较，我更建议使用经过验证的 MurmurHash3 fmix64：
     */


    var k = k0
    k = k xor (k ushr 33)
    k *= -49064778989728563L
    k = k xor (k ushr 33)
    k *= -4265267296055464877L
    k = k xor (k ushr 33)
    return k
}

inline fun hash2_fmix64(a: Long, b: Long): Long {
    return fmix64(a xor java.lang.Long.rotateLeft(b, 32))
}


