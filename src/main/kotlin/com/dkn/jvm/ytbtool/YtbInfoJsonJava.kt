package com.dkn.jvm.ytbtool

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.dkmp.ytb.pojo.YtbVideoInfoJson
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.file.name_match_exts
import com.dkn.jvm.bcommon.formatter_date_yyyyMMdd
import com.dkn.jvm.dcommon.AT2
import kotlinx.serialization.Transient
import java.io.File
import java.io.Serializable
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.serialization.Serializable as KtSerializable


/*

这个类的字段名称等设计，都要十分注意。不能随便修改。
原始数据来自yt-dlp的下载的info-json文件。
字段名称尽量保持一致，如此可以直接反序列化json到对象。不用额外编码。

 */
@KtSerializable
data class YtbInfoJsonJava(
    val id: String,
    val title: String = "",
    val description: String? = null,

    //浏览数量
    val view_count: Long = -1,
    //点赞数量
    val like_count: Long = -1,

    //    channel name
    var channel: String? = null,
    val channel_id: String? = null,
    val channel_url: String? = null,
    val webpage_url: String? = null,
    val playlist_count: Long = -1,

    val epoch: Long = -1,

    /*
        timestamp
        含义：视频的 上传时间
        单位：也是 Unix 时间戳，秒
        yt-dlp 会从 YouTube 元数据里解析视频的实际上传时间
        例子：timestamp: 1609459200 → 代表视频上传时间是 2021-01-01 00:00:00 UTC
     */
    val timestamp: Long = -1,

    //------------下面是plist的字段

    val modified_date: String? = null,


    //---------下面一般是video的字段

    //这个单位秒。
    val duration: Long = -1,

    val thumbnail: String? = null,

    // 20200828 连续的数字形式 没有其他符号
    val upload_date: String? = null,

    val channel_follower_count: Long = -1,

    val playlist_id: String? = null,
    val playlist_index: Int = -1,
    val fulltitle: String? = null,
    val width: Int = -1,
    val height: Int = -1,
    //"resolution": "640x360",
    val resolution: String = "",
    /*
    不知为何 偶尔可能在json中产生 23.0之类的数值。暂时只能使用double类型。kotlin此处要求严格类型匹配。
     */
    val fps: Double = -1.0,
    val filesize_approx: Long = -1,

    /*
    "thumbnail": "https://i.ytimg.com/vi_webp/CbeRnjtS5Gc/maxresdefault.webp",
"duration": 2520,
"upload_date": "20200704",
"channel_follower_count": 16400,

"playlist_id": "PLTl8TCrOfCZNFm4duLWlahJmM4xRleKR1",
"playlist_index": 29,
"fulltitle": "解读52本经典好书32.《怪诞行为学》可预测的非理性：人为什么做出匪夷所思的事。",

"width": 640,
"height": 360,
"resolution": "640x360",
"fps": 25,
"filesize_approx": 116279055,
     */

) : Serializable {

    //    用来作为临时存储
    @Transient
    var tmpfile: File? = null


    fun upload_date_LocalDate(): LocalDate {
        return LocalDate.parse(this.upload_date!!, formatter_date_yyyyMMdd)
    }

    fun upload_date_LocalDateTime(): LocalDateTime {
        return upload_date_LocalDate().atStartOfDay()
    }


    fun to_YtbInfoJson(): YtbVideoInfoJson {
//        val jstr = JSON.toJSONString(this)

        val jstr = ktx_json_oneline.encodeToString(this)

        val r = ktx_json_oneline.decodeFromString<YtbVideoInfoJson>(jstr)
        return r
        /*
        kotlinx.Json反序列化的时候，可以将缺失的字段当作null处理吗（否则将要求null的字段值必须出现在json中）
         */

    }


    /*
    "id": "PL2CGrIfYxHqXk8mwIvZGPUAUecv1aYBxM",
    "title": "2020年台湾大选",
    "description": "2020年开年初台湾将举行总统及立法委员选举。这场选举不仅涉及台湾内部政治势力消长，现任的民进党总统蔡英文是否得以连任、国民党是否重返执政，都可能牵动美、中、台三方地缘政治敏感神经。美国之音记者为您报道台湾2020大选的最新形势并邀请嘉宾为您带来分析。",

    "modified_date": "20240704",
    "view_count": 4091,
    "playlist_count": 27,
    "channel": "美国之音中文网",
    "channel_id": "UCt5zpwa264A0B-gaYtv1IpA",

        "channel_url": "https://www.youtube.com/channel/UCt5zpwa264A0B-gaYtv1IpA",

            "webpage_url": "https://www.youtube.com/playlist?list=PL2CGrIfYxHqXk8mwIvZGPUAUecv1aYBxM",

     */

    /*

 下面是 video-info-json的常用字段


"id": "CbeRnjtS5Gc",
"title": "解读52本经典好书32.《怪诞行为学》可预测的非理性：人为什么做出匪夷所思的事。",
"description": "视频链接\nhttps://youtu.be/CbeRnjtS5Gc \n\n我们为什么会浪费丰盛晚宴中的精致食物，却对一张打折优惠餐券念念不",
"channel_id": "UC-51OnePWRyp3DyaSwN-AAw",
"channel_url": "https://www.youtube.com/channel/UC-51OnePWRyp3DyaSwN-AAw",
"view_count": 3342,
"webpage_url": "https://www.youtube.com/watch?v=CbeRnjtS5Gc",
"channel": "闪读悦享",


{
  "id": "dQw4w9WgXcQ",
  "title": "Never Gonna Give You Up",
  "uploader": "RickAstleyVEVO",
  "channel_id": "UCuAXFkgsw1L7xaCfnd5JJOw",
  "upload_date": "20091025",
  "view_count": 1250000000,
  "like_count": 17000000, 这是点赞数量
  "comment_count": 850000,
  ...
}




{
    "id": "RDoB1sxOKAJyg",
    "title": "Mix - 獻給熱愛香港的人· For Those Who Love Hongkong",
    "_type": "playlist",
    "webpage_url": "https://www.youtube.com/watch?list=RDoB1sxOKAJyg&v=oB1sxOKAJyg",
    "webpage_url_basename": "watch",
    "webpage_url_domain": "youtube.com",
    "extractor": "youtube:tab",
    "extractor_key": "YoutubeTab",
    "epoch": 1708202849,
    "_version": {
        "version": "2023.11.16",
        "release_git_head": "24f827875c6ba513f12ed09a3aef2bbed223760d",
        "repository": "yt-dlp/yt-dlp"
    }
}



下面是一些video独有的字段

"thumbnail": "https://i.ytimg.com/vi_webp/CbeRnjtS5Gc/maxresdefault.webp",
"duration": 2520,
"age_limit": 0,
"upload_date": "20200704",
"channel_follower_count": 16400,

"playlist_id": "PLTl8TCrOfCZNFm4duLWlahJmM4xRleKR1",
"playlist_index": 29,
"fulltitle": "解读52本经典好书32.《怪诞行为学》可预测的非理性：人为什么做出匪夷所思的事。",

"width": 640,
"height": 360,
"resolution": "640x360",
"fps": 25,
"filesize_approx": 116279055,


     */


    companion object {

        val _dummy = YtbInfoJsonJava(id = "dummy", title = "dummy")

        val YtbInfoJsonJava.channel_id_NN get() = channel_id.NN("err82662")


        fun File.to_video_ytbdownload_infojson_file(): File {
            assert(this.name_match_exts(ext_mp4))
            val prmp4 = parse_mp4_fname_yvid(this.name)!!
            val fname = prmp4.base_part() + ".info.json"
            return File(this.parentFile, fname)
        }

        fun parse_from_ytb_infojson_file(infofile: File): YtbInfoJsonJava {
            val pij = parse_from_ytb_infojson(infofile.readText())
//            val pij = JSON.parseObject(infofile.readText(), YtbInfoJson::class.java)
            pij!!.tmpfile = infofile
            return pij

        }

        fun parse_from_ytb_infojson(infostr: String): YtbInfoJsonJava? {
            runCatching {
                val pij = ktx_json_oneline.decodeFromString<YtbInfoJsonJava>(infostr)
//                val pij = JSON.parseObject(infostr, YtbInfoJsonJava::class.java)
                return pij

            }.getOrElse { e ->
                AT2.log_error("err92918 parse err. [$infostr]")
                appLogger.error(null, e)
                return null

            }

        }

    }
}