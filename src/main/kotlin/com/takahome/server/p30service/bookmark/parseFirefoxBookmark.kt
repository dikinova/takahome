package com.takahome.server.p30service.bookmark

//import com.dkn.jvm.ytbtool.*
import com.dkn.common.acommon.NN
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.log_info
import com.dkn.dkmp.etc.FFBookMarkItem
import com.dkn.dkmp.etc.FFBookMarkItem.Companion.tag_downloading
import com.dkn.dkmp.etc.FFBookMarkItem.Companion.tag_star
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.*
import com.takahome.server.p33download.appUserPara
import com.takahome.server.p33download.user_data.bookmark.FFBKData
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType.Companion.toVideoResType
import kotlinx.serialization.json.decodeFromStream
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull


/*

 */
fun parseFirefoxBookmark(para: FirefoxBookmarkParserParaIfc, userStar: Int): FirefoxBKServiceBIfc {
    data class BkPair(val ele: FFBookMarkItem, val parent: FFBookMarkItem?)

    /*
.sortedByDescending { it.tmpTagStar ?: us.user_config().videoStar }

返回数据根据 score降序，ctime降序，提前拍好顺序
实际上是LinkedHashSet会保留顺序。

目录节点是什么样子？
    通过 typeCode区分。

这是叶子节点
   children:[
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
    },

   ]

c-2024_ytb_r-1080



     */

    val file = para.firefoxBookmarkFile// File("/media/f/UDIKIB/sw_local/firefox.json")
    log2_info("step16471 start parse ffbk. size:${file?.length()?.WTS_} file:$file")

    val docRoot = when {
        file != null -> {
            file.inputStream().use { ins ->
                ktx_json_oneline.decodeFromStream<FFBookMarkItem>(ins)
            }
        }

        else -> {
            return FirefoxBKServiceBImpl(
                file = null,
                userRoot = null,
                ytbIds = emptySet(),
                tagcntMap = emptyMap(),
                scoreMap = emptyMap(),
                ytbIdMap = emptyMap(),
                audioSet = emptySet(),
                downloadSet = emptySet()
            )
        }
    }

    fun seq_ffbmi(
        ele: FFBookMarkItem,
        parent: FFBookMarkItem? = null
    ): Sequence<BkPair> = sequence {
        when {
            ele == docRoot -> yield(BkPair(ele, null))
            ele != docRoot && parent == null -> yield(BkPair(ele, ele.parent!!))
            ele != docRoot && parent != null -> yield(BkPair(ele, parent))
            else -> AT3.never()
        }
        ele.children.forEach { c ->
            yieldAll(seq_ffbmi(c, ele))
        }
    }


    /*

    检查 除了root之外 所有title都不是空字符串

    都不能包含/字符
     */

    seq_ffbmi(docRoot).forEach { (ele, parent) ->
        AT2.assert_(ele.typeCodeType != null) {
            "err72292 ${ele.typeCode}"
        }
        when {
            parent == null -> {
                ele.parent = null
            }

            else -> {
                AT2.assert_(ele.title != null) { "err98865 ${ele.toSimpleStr()}" }
                if (false) {
                    AT2.assert_(!ele.title!!.contains("/")) {
                        "err82623 ${ele.toSimpleStr()}"
                    }
                }
                ele.parent = parent
            }
        }

    }

    val userRoot: FFBookMarkItem = run {
        var ur: FFBookMarkItem? = seq_ffbmi(docRoot)
            .firstOrNull { (ele, parent) ->
                if (para.rootTitle == null) false else ele.title == para.rootTitle
            }?.ele

        if (para.rootTitle != null) {
            ATAssert(ur != null) { "err20785 root not found. ${para.rootTitle}" }
        } else {
            ur = docRoot
        }
        ur!!
    }

    val set下划线匹配集合: Set<FFBookMarkItem> = run {
        fun f_update_匹配下划线的集合(ele: FFBookMarkItem): Set<FFBookMarkItem> {
            val sa = mutableSetOf<FFBookMarkItem>()
            ele.seq_tree().forEach { (ele: FFBookMarkItem, _parent) ->
                when {
                    ele.titleN.startsWith("_") -> sa.add(ele)
                    sa.contains(ele.parent) -> sa.add(ele)
                    else -> AT3.do_nothing()
                }
            }
            return sa
        }
        f_update_匹配下划线的集合(userRoot)
    }


    fun sequence_ytburl_ele(
        ele: FFBookMarkItem = userRoot
    ): Sequence<FFBookMarkItem> = sequence {
        /*
        遍历每一个有效的ytb url元素。 top down
         */
        val ytbid: YtbIdSimple? by lazy { ele.parse_yvid() }

        when {
            ele.isFolder -> {
                ele.children.forEach { c ->
                    yieldAll(sequence_ytburl_ele(ele = c))
                }
            }

            ele in set下划线匹配集合 -> {}
            ytbid == null -> {}
            ytbid != null -> {
                yield(ele)
            }
        }

    }


    val mapDirResolution: Map<FFBookMarkItem, VideoResolutionType> = run {
        /*
        目录分辨率。来自目录名称的分辨率设置。
        这个分辨率数值 没有考虑用户级别的缺省分辨率的配置。
        仅仅考虑目录中设定的分辨率。如果目录树没有设置分辨率，将不会加入到map集合之中。

        cx_r-480

         */
        fun f_update_DirResolution(userRoot: FFBookMarkItem): Map<FFBookMarkItem, VideoResolutionType> {

            val map = mutableMapOf<FFBookMarkItem, VideoResolutionType>()
            val lowLimit = VideoResolutionType.RES360
            userRoot.seq_tree().forEach { (ele, parent) ->
                val resValue: VideoResolutionType? by lazy {
                    parse_map_from_dirlike_name(ele.titleN)["r"]
                        ?.toIntOrNull()?.toVideoResType()
                }

                when {
                    ele == userRoot -> {
                        AT3.do_nothing() // map[ele] = null
                    }

                    ele in set下划线匹配集合 -> {
                        AT3.do_nothing() // map[ele] = null
                    }

                    ele.isFolder
                            && ele.titleN.startsWith("cx_")
                            && resValue != null -> {
                        map[ele] = (map[ele.parent] ?: lowLimit).res
                            .coerceAtLeast(resValue!!.res).toVideoResType()!!
                    }

                    map[ele.parent] != null -> {
                        map[ele] = map[ele.parent]!!
                    }

                    else -> {
                        AT3.do_nothing()
                    }
                }

            }
            return map
        }
        f_update_DirResolution(userRoot)
    }

    if (false) {
        /*
        这个设计已经废弃。暂时用不上。后续版本也许可能启用。
         */
        fun parse_url_VideoRes(url: String): VideoResolutionType? {
            fun String.toVideoRes(): VideoResolutionType? {
                if (!this.startsWith("https://")) {
                    return null
                }
                val httpurl = this.toHttpUrlOrNull() ?: return null

                val r = parseYtbItemFromStrLine(this) ?: return null
                val vr = httpurl.queryParameter(FFBKData.YtbRes_tag)?.toIntOrNull()?.toVideoResType() ?: return null
                return vr
            }
            return url.toVideoRes()
        }
    }


    /*
    url
    目录分辨率
    链接分辨率
    title？保留一个即可？

     */

    val ytbIdMap: Map<YtbIdJava, FFBookMarkItem> = run {
        fun update_YtbIdMap(userRoot: FFBookMarkItem): Map<YtbIdJava, FFBookMarkItem> {
            val r: Map<YtbIdJava, List<FFBookMarkItem>> = userRoot.seq_tree()
                .map { (ele, parent) ->
                    when {
                        ele.isFolder -> Pair(ele, null)
                        ele in set下划线匹配集合 -> Pair(ele, null)
                        else -> Pair(
                            ele,
                            parseYtbItemFromStrLine(ele.uri ?: "")
                                ?.ytbid?.toYtbIdJava()
                        )
                    }
                }
                .filter { it.second != null }
                .map { (ele, yui) -> Pair(yui, ele) }
                .groupBy({ it.first!! }, { it.second })

            /*
            同一个视频出现在不同分类之下 采用最后加入的书签
             */
            val r2: Map<YtbIdJava, FFBookMarkItem> = r.mapValues { (k, v) ->
                val v2 = v.sortedBy { it.dateAdded }.last()
                k.tmpFFBKGuid = v2.guid!!
                k.folderResolution = mapDirResolution[v2]
                v2
            }
            return r2
        }
        update_YtbIdMap(userRoot)

    }

    val userAudioTags = appUserPara.firefox_audio_tags
    ytbIdMap.forEach { id: YtbIdJava, item: FFBookMarkItem ->
        val _tks = item.split_tag_tokens()
        id.tmpTagStar = item.tag_star()
        id.tmpTags = _tks.toList()
        id.tmpTagAudio = _tks.intersect(userAudioTags).isNotEmpty()
        id.tmpTagDownload = if (id.tmpTagAudio!!) true else item.tag_downloading(para.downloadingTags)
    }

    if (false) {
//        val a1 = ytbIdMap[test_yvid].NN("err14290")
        val b = ytbIdMap.keys.firstOrNull { it.id == test_yvid.id }.NN("err92496")
        log_info("step38513 ${b.tmpTagAudio} ${b.tmpTags} $b")
    }

    val ytbids2: Set<YtbIdJava> = ytbIdMap.asSequence()
        .filter { (k, v) ->
            val ex = k.tmpTags!!.intersect(para.excludeByTags)
            ex.isEmpty()
        }
        .sortedWith(
            compareBy<Map.Entry<YtbIdJava, FFBookMarkItem>> {
                -(it.key.tmpTagStar ?: userStar)
            }
                .thenBy { -it.value.dateAdded }
        )
        .map { it.key }
        .toSet()

    val audioSet = ytbids2.asSequence().filter { it.tmpTagAudio!! }.toSet()


    val tagcntMap: Map<String, Int> = run {
        /*
        遍历 将tag解析并完成计数
         */
        val sa = mutableMapOf<String, Int>()
        userRoot.seq_tree().forEach { (ele: FFBookMarkItem, _parent) ->
            when {
                ele.isFolder -> {}
                ele in set下划线匹配集合 -> {}
                else -> {
                    val tokens = ele.split_tag_tokens()
                    for (tkn in tokens) {
                        val v = sa.getOrDefault(tkn, 0)
                        sa[tkn] = v + 1
                    }
                }
            }
        }
        sa
    }

    val scoreMap: Map<YtbIdSimple, Int> = run {
        /*
        遍历 将url解析并完成tag解析和score计算。

        score大小在0-999之间。
            0表示某个yvid没有手动score

         -1表示没有手动打分 （没有对应的L-123之类的标签）

        L-123

L-3
L-4
L-377
L-388
L-5
L-6

         */
        val regexScore = Regex("""L-\d{1,3}""")

        fun fparse(ttk: String): Int? {
            /*
            如果是L-123这种格式 返回对应的数值
            L-1 L-12 L-123
            否则 返回null

            score大小在0-999之间。

            kotlin中匹配 L-xxx 其中xxx是1-3个数字 用正则如何写 看字符串是否匹配这个正则？

            L-1 -> 100
            L-12 -> 120
            L-001 -> 1
            L-4 -> 400
            L-377 -> 377

             */
            if (!regexScore.matches(ttk)) {
                return null
            }

            val dstr = ttk.drop("L-".length)

            return dstr.padEnd(3, '0').toInt()


        }

        val sa = mutableMapOf<YtbIdSimple, Int>()

        sequence_ytburl_ele().forEach { ele: FFBookMarkItem ->
            val yvid = ele.parse_yvid().NN("err26265")
            val tokens = ele.split_tag_tokens()
            val score = tokens.mapNotNull { fparse(it) }.maxOrNull() ?: -1
            val v = sa.getOrDefault(yvid, -1)
            sa[yvid] = maxOf(v, score)
        }

        sa
    }


    val r = FirefoxBKServiceBImpl(
        file = para.firefoxBookmarkFile,
        userRoot = userRoot,
        tagcntMap = tagcntMap,
        scoreMap = scoreMap,
        ytbIds = ytbids2,
        ytbIdMap = ytbids2.map { it to it }.toMap(),
        audioSet = audioSet,
        downloadSet = ytbids2.filter { it.tmpTagDownload!! }.toSet()
    )

    log_info("step38513 audio:${audioSet.size}")

    return r
}