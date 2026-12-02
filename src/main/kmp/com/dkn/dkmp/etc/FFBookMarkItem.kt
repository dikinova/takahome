package com.dkn.dkmp.etc

import com.dkn.common.acommon.trimToNull
import com.dkn.dkmp.etc.FFBookMarkItem.Companion.firefox_bookmark_tag_splitor
import com.dkn.dkmp.ytb.YtbUrlItem
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p30service.bookmark.FFBkTypeCode
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient as KsTransient


/*

{
    "guid": "root________",
    "title": "",
    "index": 0,
    "dateAdded": 1774687525228000,
    "lastModified": 1774687679824000,
    "id": 1,
    "typeCode": 2,
    "type": "text/x-moz-place-container",
    "root": "placesRoot",
    "children": [
        {"guid":"HgZNVfR6KDt1",
        "title":"快完蛋了！垃圾时间 - YouTube",
        "index":0,
        "dateAdded":1703841408852000,
        "lastModified":1715000481000000,
        "id":553,
        "typeCode":1,
        "type":"text/x-moz-place",
        "uri":"https://www.youtube.com/watch?v=ZwVfEn52liA"}

kotlinx.Serilizable 是否会干扰 fastjson2.JSON.parseObject函数?
确实是相互干扰的。注释之后就没有问题了？？

 */
@Serializable
class FFBookMarkItem(
    val title: String?,
    val index: Int,
    val guid: String? = null,
    val tags: String? = null,
    val typeCode: Int,
    val uri: String? = null,
    val type: String? = null,
    //ff中原始数据的单位是微秒。
    val dateAdded: Long = 0,
    val lastModified: Long = 0,
    val id: Long = 0,
    var ytburl: String? = null,
    val children: List<FFBookMarkItem> = emptyList(),
) {
    var top_folder_title: String? = null
    var tmpIdx: Int = 0

    val titleN: String get() = title!!

//    @KsTransient
//    var tmpPath: String? = null


    @KsTransient
    val typeCodeType: FFBkTypeCode? get() = FFBkTypeCode.fromIndex(typeCode)

    @KsTransient
    var parent: FFBookMarkItem? = null

    @KsTransient
    val isFolder: Boolean get() = typeCodeType == FFBkTypeCode.FFBkTypeCode_folder


    fun seq_tree(): Sequence<Pair<FFBookMarkItem, FFBookMarkItem?>> = sequence {
        /*
        对这个tree进行前序遍历（遍历顺序是 top down，目录在前，子元素在后）
         */
        yield(Pair(this@FFBookMarkItem, parent))

        children.forEach { c ->
            yieldAll(c.seq_tree())
        }

    }

    @KsTransient
    var tmpFolderRes: Int? = null

    var tmpUrlRes: Int? = null

    var tmpYtbItem: YtbUrlItem? = null
    var tmp_obj_ctime: Long = 0

    /*
    记录 L5 L4 L3 L2的分类。
     */
    var tmpInfoSet: MutableList<String> = mutableListOf()

//    var tmpTagStar: Int? = null
//
//    var tmpTagDownloading: Boolean = false

    fun split_tag_tokens(): Set<String> {
        /*
        tag分割符号 包括 逗号 空格等等
        L-45, L-450 L-4

         */
        val ts = tags ?: return emptySet()

        return ts.split(firefox_bookmark_tag_splitor)
            .mapNotNull { it.trimToNull() }
            .toSet()
    }

    fun toSimpleStr(): String {
        return toString()
    }

    override fun toString(): String {
        val ss = """
            guid="$guid"          
            title="${title?.take(60)}"
            uri="$uri"            
            tags="$tags"
            typeCode="$typeCode"
            
            
        """.trimIndent().trim()
        return ss
    }


    /*


        "guid": "G0fXf1mmfveW",
        "title": "想提高逻辑思维能力？可以考虑看看这本书 - YouTube",
        "index": 2503,
        "dateAdded": 1707747422232000,
        "lastModified": 1715000481000000,
        "id": 3732,
        "typeCode": 1,
        "tags": "L-3",
        "type": "text/x-moz-place",
        "uri": "https://www.youtube.com/watch?v=TKal35p2w_I"

title="第二講：五權分治、平等相維—權力分立原則的理論與實務（110學年度）➤〈進階憲法對話〉 - YouTube"

 */

    companion object {

        val firefox_bookmark_tag_splitor: Regex by lazy {
            /*
            //包括 逗号 分号 空格等空白字符
            // 中文逗号?
             */

            """  [,;\s]+ """.trim().toRegex()
        }

        val starRegex = Regex("L-\\d{1,3}")

        fun FFBookMarkItem.tag_downloading(tags: Set<String>): Boolean {
            return this.split_tag_tokens().firstOrNull { tag ->
                tag in tags
//                tag.equals("L-download", ignoreCase = true)
            } != null
        }

        fun ftest01(): Boolean {
            assert(starRegex.matches("L-123"))
            assert(starRegex.matches("L-1233").not())
            assert(starRegex.matches("L-1"))
            return true
        }

        fun FFBookMarkItem.tag_star(): Int? {
            AT2.assert_("3".padEnd(5, '0') == "30000")
            assert(ftest01())

            val ns: Int? = this.split_tag_tokens()
                .filter { starRegex.matches(it) }
                .map { it.drop("L-".length).padEnd(3, '0').toInt() }
                .maxOrNull()

            ATAssert(ns == null || ns in 0..999) { "err68675 $ns" }

            val star = when (ns) {
                null -> ns
                in 0..199 -> 1
                in 200..299 -> 2
                in 300..399 -> 3
                in 400..499 -> 4
                in 500..999 -> 5
                else -> AT3.never()
            }
            ATAssert(star == null || star in 1..5) { "err25969" }
            return star
        }

    }

}

fun f_test_tagsplitor() {
    val a = "b,a;,;d c   e"

    check(a.split(firefox_bookmark_tag_splitor).size == 5)
}


data class BmkTag(val value: String) {

}

