package com.takahome.server.p35parser.search

//import com.takahome.p35parser.meili.etc.Hash64Utils
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.p35parser.meili.etc.GuavaHashUtils
import com.takahome.server.p35parser.solr.VideoSearchDocIfc
//import com.takahome.server.p35parser.solr.test_old.IVideoSearchDoc
import kotlinx.serialization.Serializable
import org.apache.commons.codec.digest.DigestUtils


@Serializable
class YtbVideoDoc(
    /*
    等于 yvid
     */
    override val id: String,

    override val title: String,

    val meta_json: YtbMetaJson = YtbMetaJson._dummy,

    val ytb_info_json: YtbInfoJsonJava = YtbInfoJsonJava._dummy,

    val file_path: String = "",

//    val ytbMetaJson: YtbMetaJson,

    /*
    用户的星级评价。正常数值在1-5之间。其他数值表示未知。
     */
    val star: Int = 0,


    override val score:Int=0,

    /*
    可能来自ffbookmark 也可能来自其他来源的tag
    采用自定义的方式进行分割 就是提前完成tokenize的划分（meilisearch并不支持动态的模糊匹配）
     */
    override val tags: List<String> = emptyList(),

    val tag_downloading: Boolean = false,


    ) : IDocKeyPojo, VideoSearchDocIfc {

    /*
    
这个字段 可能在meilisearch中可能用到。目前还没用。
比如 通过mtime作为一个版本时间戳的字段，决定某个数据是否需要更新。
meilisearch插入数据的成本非常高。
作为内容标记。
this.chash
md5(tojson(this))

xxHash64 / MurmurHash3_64	64 bits	8 Bytes (Base64 约 11 Char, Hex 16 Char)
适合 < 1000 万 级别文档。

优先选择 xxHash64，数据库字段设计为 BIGINT（仅占 8 字节）。既实现了极致的写入与比对速度，又将存储开销降到了最低。


*/
    override var chash: Long = 0


    override val yvid: YtbIdJava
        get() = this.id.toYtbIdJava()

//    override val score: Int
//        get() = star

    override val note: String
        get() = ytb_info_json.description ?: ""

    fun check_before_insertdb() {
        assert(star in 0..5) { "err95105" }


    }

    fun tags_str(): String {
        return tags.joinToString(", ")
    }

    fun cal_chash(cv: Long = 0): Long {
        val ochash = this.chash
        this.chash = cv
        val jstr = ktx_json_oneline.encodeToString(this)
        val ch = GuavaHashUtils.murmur3To64Bit(jstr)
//        val ch = Hash64Utils.xxHash64(jstr)
        this.chash = ochash
        return ch
    }

    companion object {

    }
}

fun String.hash_murmur3To64Bit(): Long {
    val jstr = this
    val ch = GuavaHashUtils.murmur3To64Bit(jstr)
    return ch

}

fun String.hash_md5hex(): String {
    return DigestUtils.md5Hex(this)
}