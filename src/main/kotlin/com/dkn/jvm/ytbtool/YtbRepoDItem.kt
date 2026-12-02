package com.dkn.jvm.ytbtool

import com.dkn.common.acommon.NN
import com.dkn.dkmp.ytb.ext_description
import com.dkn.dkmp.ytb.ext_json
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import kotlinx.serialization.Transient
import java.io.File
import java.io.Serializable

/*
核心类之一。
 */
@kotlinx.serialization.Serializable
class YtbRepoDItem(
    val idx: Int=-1,
    val isNormalFile: Boolean,
    //本身的yvid or ypid
    val iv: String? = null,
    val ip: String? = null,
    //parent的yvid or ypid
    val p_iv: String? = null,
    val p_ip: String? = null,

    /*
    没有.分隔符
     */
    val ext: String? = null, // mp4 jpg json ...

    val length: Long = -1,

    val sfi: SimpleFileItemJava,

    ) : Serializable {

    @Transient
    val file: File = sfi.file

    /*
    这个字段似乎已经弃用。只在极其个别地方使用。应该逐步废弃。
     */
    @Transient
    var metajson: YtbMetaJson? = null

    @Transient
    var tmp_infojson: YtbInfoJsonJava? = null

    var tmp_md5hash: String? = null

    val iv_is_null get() = iv == null
    val iv_is_not_null get() = iv != null

    fun to_simple_str(): String {
        return "file:$file"
    }


    override fun hashCode(): Int {
        return file.hashCode()
    }

    override fun equals(other: Any?): Boolean {
        val od = other as YtbRepoDItem
        return file.equals(od.file)
    }

    val yid: String?
        get() {
            return iv ?: (ip ?: null)
        }

    fun check() {
        val r = !(p_iv != null && p_ip != null)
        assert(r) { file }
        if (isNormalFile) {
            assert(p_iv != null || p_ip != null) { file }
            if (true) {
                /*
                某些 description文件好像是0字节
                 */
                assert(ext in listOf(ext_description, ext_json, "webp", "jpg") || length > 0) { file }
            }
            assert(fa(file)) { file }

        } else {
            assert(p_iv == null && p_ip == null) { file }
        }

    }

    companion object {
        fun fa(f: File): Boolean {
            return true
        }


        val YtbRepoDItem.tmp_infojson_NN get() = this.tmp_infojson.NN("err48612")
        val YtbRepoDItem.tmp_duration get() = this.tmp_infojson_NN.duration

    }
}