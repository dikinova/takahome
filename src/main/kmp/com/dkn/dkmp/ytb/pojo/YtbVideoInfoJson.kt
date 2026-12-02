package com.dkn.dkmp.ytb.pojo

import com.dkn.common.acommon.NN
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

/*
原始数据来自yt-dlp的下载的info-json文件。

字段名称尽量保持一致，如此可以直接反序列化json到对象。不用额外编码。


 */
@Serializable
@JsonIgnoreUnknownKeys
data class YtbVideoInfoJson(
    val id: String,
    val title: String? = null,
    val description: String? = null,

    //浏览数量
    val view_count: Long = -1,
    //点赞数量
    val like_count: Long = -1,

    //    channel name
    var channel: String?,
    val channel_id: String?,
    val channel_url: String?,
    val webpage_url: String?,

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
    val playlist_count: Long = -1,
    val playlist: String? = null,//一般也应该是title
    val playlist_id: String? = null,
    val playlist_index: Int = -1,
    val playlist_title: String? = null,

    val playlist_uploader: String? = null,
    val playlist_uploader_id: String? = null,
    val playlist_channel: String? = null,
    val playlist_channel_id: String? = null,
    val playlist_webpage_url: String? = null,


    /*



     */


    //---------下面一般是video的字段

    //这个单位秒。
    val duration: Long = -1,

    val thumbnail: String?,

    // 20200828
    val upload_date: String?,

    val channel_follower_count: Long = -1,


    val fulltitle: String? = null,
    val width: Int = -1,
    val height: Int = -1,
    //"resolution": "640x360",
    val resolution: String = "",
    val fps: Int = -1,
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

) {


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


    /*


查询plist的item中 PListVideoMeta.output_line 中存储的内容 其中的结构如下：

{
    "_type": "url",
    "ie_key": "Youtube",
    "id": "ZPYDUujrnLw",
    "url": "https://www.youtube.com/watch?v=ZPYDUujrnLw",
    "title": "\u3010\u6709\u58f0\u4e66\u3011\u300a\u4e09\u5341\u5c81\uff0c\u4e00\u5207\u521a\u521a\u5f00\u59cb\u300b\u2014 \u674e\u5c1a\u9f99 \u7b2c\u56db\u96c6",
    "description": null,
    "duration": 5411,
    "channel_id": "UCle_bepZcPhVLfXHw2QpfKA",
    "channel": "\u3010\u6709\u58f0\u4e66\u3011\u7d2b\u4e01\u9999\u8bfb\u4e66",
    "channel_url": "https://www.youtube.com/channel/UCle_bepZcPhVLfXHw2QpfKA",
    "uploader": "\u3010\u6709\u58f0\u4e66\u3011\u7d2b\u4e01\u9999\u8bfb\u4e66",
    "uploader_id": "@LilacForReading",
    "uploader_url": "https://www.youtube.com/@LilacForReading",
    "thumbnails": [
        {
            "url": "https://i.ytimg.com/vi/ZPYDUujrnLw/hqdefault.jpg?sqp=-oaymwE1CKgBEF5IVfKriqkDKAgBFQAAiEIYAXABwAEG8AEB-AH6CYAC0AWKAgwIABABGD8gUChlMA8=&rs=AOn4CLCeHyq9lsVZO1_yUuE2JEg3q333iQ",
            "height": 94,
            "width": 168
        },
        {
            "url": "https://i.ytimg.com/vi/ZPYDUujrnLw/hqdefault.jpg?sqp=-oaymwE1CMQBEG5IVfKriqkDKAgBFQAAiEIYAXABwAEG8AEB-AH6CYAC0AWKAgwIABABGD8gUChlMA8=&rs=AOn4CLDdk-r7QfePdaABEM1xnG-o1eRCjA",
            "height": 110,
            "width": 196
        },
        {
            "url": "https://i.ytimg.com/vi/ZPYDUujrnLw/hqdefault.jpg?sqp=-oaymwE2CPYBEIoBSFXyq4qpAygIARUAAIhCGAFwAcABBvABAfgB-gmAAtAFigIMCAAQARg_IFAoZTAP&rs=AOn4CLB9-xTjb_edZWWSA8u1ni2GuIY_lg",
            "height": 138,
            "width": 246
        },
        {
            "url": "https://i.ytimg.com/vi/ZPYDUujrnLw/hqdefault.jpg?sqp=-oaymwE2CNACELwBSFXyq4qpAygIARUAAIhCGAFwAcABBvABAfgB-gmAAtAFigIMCAAQARg_IFAoZTAP&rs=AOn4CLA3mbZJEjXm3aJhP_kIzv-VZ2Z_2A",
            "height": 188,
            "width": 336
        }
    ],
    "timestamp": null,
    "release_timestamp": null,
    "availability": null,
    "view_count": 2,
    "live_status": null,
    "channel_is_verified": null,
    "__x_forwarded_for_ip": null,
    "webpage_url": "https://www.youtube.com/watch?v=ZPYDUujrnLw",
    "original_url": "https://www.youtube.com/watch?v=ZPYDUujrnLw",
    "webpage_url_basename": "watch",
    "webpage_url_domain": "youtube.com",
    "extractor": "youtube",
    "extractor_key": "Youtube",
    "playlist_count": 5,
    "playlist": "\u3010\u6709\u58f0\u4e66\u3011\u300a\u4e09\u5341\u5c81\uff0c\u4e00\u5207\u521a\u521a\u5f00\u59cb\u300b\u2014 \u674e\u5c1a\u9f99",
    "playlist_id": "PLK118D9qdsiF6bdMAz2CUbBhxk4WwJ1bd",
    "playlist_title": "\u3010\u6709\u58f0\u4e66\u3011\u300a\u4e09\u5341\u5c81\uff0c\u4e00\u5207\u521a\u521a\u5f00\u59cb\u300b\u2014 \u674e\u5c1a\u9f99",
    "playlist_uploader": "\u3010\u6709\u58f0\u4e66\u3011\u7d2b\u4e01\u9999\u8bfb\u4e66",
    "playlist_uploader_id": "@LilacForReading",
    "playlist_channel": "\u3010\u6709\u58f0\u4e66\u3011\u7d2b\u4e01\u9999\u8bfb\u4e66",
    "playlist_channel_id": "UCle_bepZcPhVLfXHw2QpfKA",
    "playlist_webpage_url": "https://www.youtube.com/playlist?list=PLK118D9qdsiF6bdMAz2CUbBhxk4WwJ1bd",
    "n_entries": 5,
    "playlist_index": 4,
    "__last_playlist_index": 5,
    "playlist_autonumber": 4,
    "epoch": 1775902122,
    "duration_string": "1:30:11",
    "release_year": null,
    "_version": {
        "version": "2026.03.17",
        "current_git_head": null,
        "release_git_head": "04d6974f502bbdfaed72c624344f262e30ad9708",
        "repository": "yt-dlp/yt-dlp"
    }
}


     */


    companion object {

        val YtbVideoInfoJson.channel_id_NN get() = channel_id.NN("err82662")


    }
}