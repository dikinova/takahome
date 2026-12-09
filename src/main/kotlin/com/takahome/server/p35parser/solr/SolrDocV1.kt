package com.takahome.server.p35parser.solr

import com.dkn.common.acommon.ktx_json_oneline
import kotlinx.serialization.Serializable
import org.apache.solr.client.solrj.beans.Field

@Serializable
class SolrDocV1() : CalCHashIfc {
    @Field
    var id: String? = null

    /*
    这个是所有有效内容的hash 判断内容是否发生了变动。
     */
    @Field
    override var chash: Long = 0

    @Field
    var title: String? = null

    @Field
    var note: String? = null // 省略 getter/setter 和构造方法

    /*
    用来保存metajson的文本。不用来检索，仅仅用来存储。
     */
    @Field
    var metaJson: String? = null

    @Field
    var star: Int? = 0

    @field:Field
    var tag: List<String>? = null

    @Field
    var content: String? = null

    /*
    所属的channel name
     */
    @Field
    var chan: String? = null

    /*
    所属的channel id
     */
    @Field
    var chanid: String? = null

    /*
    这是 download-date的整数形式。比如 20250101 20251231的形式

    是这个yvid之下的最后一个成功下载mp4文件的mtime时间来计算。

    todo 为了方便排序 应该增加一个下载的秒数。？ 最后成功下载的秒数值。？方便根据下载时间排序？

     */
    @Field
    var dd: Int? = 0

    /*
    这是 upload-date的整数形式。比如 20250101 20251231的形式
     */
    @Field
    var ud: Int? = 0

    /*
    视频播放的时间长度。
    ytdlp中的数据单位是秒。
    此处改成分钟。不足60秒则是0分钟。
     */
    @Field
    var duration: Int? = 0

    /*
    此处 对应ffbk之中的tag-score。具体怎么设计，还要完成详细方案。
     */
    @Field
    var score: Int? = 0


    /*
    点赞数量
  "like_count": 17000000, 这是点赞数量
     */
    @Field
    var likec: Long? = 0L

    /*


    "view_count": 1250000000,
    "comment_count": 850000,

    语法改造，改造为类似everything那样的形式？


    todo 此外 这个文件似乎也可以不仅仅对应下载成功的情况。还可以包括下载不成功的情况。
        这个文件并不是跟mp4文件对应的，而是跟yvid对应的。

     */

    override fun to_json_str(): String {
        return ktx_json_oneline.encodeToString(this)
    }


    companion object {



    }
}