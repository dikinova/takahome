@file:Suppress("SpellCheckingInspection")

package com.dkn.z_taka_etc.p42etc.old


import com.dkn.common.acommon.size_1MB
import com.dkn.dkmp.ytb.*
import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.ytbtool.parse_CListMD_to_channel_pairs_simple_b
import com.dkn.jvm.ytbtool.to_chaid_pairs_simple_a
import com.dkn.jvm.ytbtool.to_chaids_simple_map_a
import com.takahome.server.p33download.load_resfile_as_str
import com.takahome.server.p33download.user_data.zdkn.f_calsize_通过分辨率和时间长度进行估算

interface IYtbChannelLib {

    val chaids_202509_esl: Map<String, YtbChannelInfo>
    val chaids_202509_news: Map<String, YtbChannelInfo>
    val chaids_202509_etc: Map<String, YtbChannelInfo>
    val chaids_202509_人文政治: Map<String, YtbChannelInfo>
    val chaids_202509_新闻: Map<String, YtbChannelInfo>

    // id -> YCInfo
    val all_channels: Map<String, YtbChannelInfo>

    val cids_cats_map202509a: Map<String, List<String>>

    val plistids_202509_news_plist: Map<String, String> get() = _plistids_202509_news_plist


    fun print_info(): String


    fun channel_default_res(chaid: String): Int {
        /*
        可能是某个cha并不在此本地数据库中
         */
        return all_channels[chaid]?.resolution ?: return 480

    }

    companion object {

        val zac_filenames = listOf(
            "zac_yt_esl",
            "zac_yt_news",
            "zac_yt_新闻",
            "zac_yt_评论",
        )


    }

}


fun fzac_chans(): List<YtbChannelInfo> {
    val r = IYtbChannelLib.zac_filenames.flatMap { fbn ->
        load_chacfg_resfile("$fbn.adoc").values
    }
    return r
}


val chalib_2025: IYtbChannelLib by lazy {

    val ra = listOf(_chaids_202509_esl, (_chaids_202509_news), (_chaids_202509_etc))
    val rb = listOf(_chaids_202509_新闻, (_chaids_202509_人文政治))

    val rc = listOf(cids_202509_AI美图_1080)

    val rr = ra + rb + rc
    assert(rr.all { it.isNotEmpty() })

    var allchas: Map<String, YtbChannelInfo> = rr
        .flatMap { it.values }
        .toList()
        .let { chas: List<YtbChannelInfo> ->
            val m = chas.associateBy { it.id }
            val m2 = chas.groupBy { it.id }
            //id不能重复
            assert(chas.size == m.size) {
                "err50867 bad ids:${
                    m2.entries.filter { it.value.size > 1 }.map { it.key }
                } "
            }
            //所有id的length是同一的
            assert(chas.distinctBy { it.id.length }.size == 1) { "err56512" }


//            if()

            m
        }

    val zac_chans: Map<String, YtbChannelInfo> = fzac_chans().associateBy { it.id }

    /*
说明：
+ 会创建一个新的 Map；
如果两个 map 有相同的 key，则 右边的 map 覆盖左边的值；
原来的 map 不会被修改（是不可变操作）。
     */
    allchas = zac_chans + allchas

    val cids_cats_map202509a: Map<String, List<String>> by lazy {
        f_build_map_id2cat()
    }

    log2_info("step95777 all channels:${allchas.size}")

    val robj = object : IYtbChannelLib {


        override fun print_info(): String {
            val r = """
            esl: ${chaids_202509_esl.size}
            news: ${chaids_202509_news.size}
            etc: ${chaids_202509_etc.size}
            政治: ${chaids_202509_人文政治.size}
            新闻: ${chaids_202509_新闻.size}
            美图: ${cids_202509_AI美图_1080.size}
            all: ${all_channels.size}
                
            """.trimIndent().trim()
            return r

        }

        override val chaids_202509_esl: Map<String, YtbChannelInfo> = _chaids_202509_esl
        override val chaids_202509_news: Map<String, YtbChannelInfo> = (_chaids_202509_news)
        override val chaids_202509_etc: Map<String, YtbChannelInfo> = (_chaids_202509_etc)
        override val chaids_202509_人文政治: Map<String, YtbChannelInfo> = (_chaids_202509_人文政治)
        override val chaids_202509_新闻: Map<String, YtbChannelInfo> = _chaids_202509_新闻
        override val all_channels: Map<String, YtbChannelInfo> = allchas

        override val cids_cats_map202509a: Map<String, List<String>> = cids_cats_map202509a


    }

    return@lazy robj


}

private fun f_build_map_id2cat(): Map<String, List<String>> {
    /*
channel_id -> ["esl"]
 */

    val r = (
            _chaids_202509_esl.keys.map {
                Pair(it, Cat_esl)
            }//
                    +
                    _chaids_202509_news.keys.map {
                        Pair(it, Cat_news)
                    }//
                    +
                    _chaids_202509_etc.keys.map {
                        Pair(it, Cat_etc)
                    }//
                    +
                    _chaids_202509_人文政治.keys.map {
                        Pair(it, Cat_politics人文政经)
                    }//
                    +
                    _chaids_202509_新闻.keys.map {
                        Pair(it, Cat_news新闻)
                    }//
            //
            ).associate { Pair(it.first, listOf(it.second)) }

    log2_info("step31441 cids_cats_map202509a size:${r.size}")

    return r
}


fun fxxxx__() {
    run {

        val YtbChaMissSweet = YtbChannelInfo(
            id = ChannelId_MissSweet,
            title = ChannelName_MissSweet,
            resolution = VideoRes1080,
            maxFilesize = size_1MB * 100,
        )

        val YtbChaMyMelodyMuse = YtbChannelInfo(
            id = ChannelId_MyMelodyMuse,
            title = ChannelName_MyMelodyMuse,
            resolution = VideoRes1080,
            maxFilesize = size_1MB * 100,
        )

        val YtbChaDaShen = YtbChannelInfo(
            id = Channel100_Dasheng.chanId,
            title = Channel100_Dasheng.key,
            resolution = VideoRes480,
            maxFilesize = size_1MB * 500,
        )


        val abcnews = YtbChannelInfo(
            id = ChannelName_ABCNews,
            title = ChannelName_ABCNews,
//            maxn = 5,
//            pids = listOf("", "")
        )

        val YtbChaUkparliament = YtbChannelInfo(
            id = "UCMasyWuE1P2AaEKw_FkGq9g",
            title = "ukparliament",
//            pids = listOf("", "")
        )
    }
}


fun load_chacfg_resfile(filename: String): Map<String, YtbChannelInfo> {
    return load_resfile_as_str(filename)
        .parse_CListMD_to_channel_pairs_simple_b()
        .let { infos ->
            val m = infos.associateBy { it.id }
            m.values.forEach { it.from_file_name = filename }
            assert(m.size == infos.size && m.isNotEmpty()) {
                "err80054 duplicate id. fn:$filename"
            }
            m
        }

}

private val _chaids_202509_news: Map<String, YtbChannelInfo> by lazy {
    load_chacfg_resfile("channels_news.adoc")
}

private val _chaids_202509_esl: Map<String, YtbChannelInfo> by lazy {
    load_chacfg_resfile("channels_esl.adoc")
}

private val _chaids_202509_etc: Map<String, YtbChannelInfo> by lazy {
    load_chacfg_resfile("channels_etc.adoc")

}

private val _chaids_202509_人文政治: Map<String, YtbChannelInfo> by lazy {
    load_chacfg_resfile("channels_政治.adoc")
}

private val _chaids_202509_新闻: Map<String, YtbChannelInfo> by lazy {
    load_chacfg_resfile("channels_新闻.adoc")
}


//-----------------------------------------------------


val cids_202509_jkj_黑名单: Set<String> by lazy {

    cids_202509_AI美图_1080.keys
//    """
//
//UC3AeXGhuw3clnWa2Awb7PnQ, 銀座の影
//UCAPQ1Je5zwacpnoEU0dfDJw, MyMelodyMuse
//UC2PfMJ_Ll5P7wqGqmPH1aDQ, MissSweet
//
//
//    """.to_chaids_simple_map_a()
}

val Res1080 = 1080
val Res720 = 720
val Res480 = 480
val Res360 = 360


val cids_202509_AI美图_1080: Map<String, YtbChannelInfo> by lazy {

    load_resfile_as_str("channels_beauty.adoc").parse_CListMD_to_channel_pairs_simple_b()
        .associateBy { it.id }
        .also {
            it.values.forEach {
                it.resolution = Res1080
                it.maxFilesize = f_calsize_通过分辨率和时间长度进行估算(res = Res1080, secs = 60 * 6) //size_1MB * 200
            }
        }

}


private val _plistids_202509_news_plist: Map<String, String> by lazy {
    load_resfile_as_str("news_plist_2025.adoc")
        .to_chaids_simple_map_a()
}

val ChanId_銀座の影 = "UC3AeXGhuw3clnWa2Awb7PnQ"


val _chaIds_high_20250905_001 by lazy {
    load_resfile_as_str("chaIds_high_20250905_01.adoc")
}

val chaIds_high_20250905_01: List<Pair<String, String>> by lazy {
    _chaIds_high_20250905_001.to_chaid_pairs_simple_a()
}


val chaIds_high_20250905_01_map: Map<String, String> by lazy {
    chaIds_high_20250905_01.toMap()
}

