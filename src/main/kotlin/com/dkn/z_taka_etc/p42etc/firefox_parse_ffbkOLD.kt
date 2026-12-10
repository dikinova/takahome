@file:Suppress("SpellCheckingInspection")

package com.dkn.z_taka_etc.p42etc

//import com.dkn.takahome.p37download.download.bookmark.f_load_DUR_from_Firefox书签文件
import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.trimToSingleLine
import com.dkn.dkmp.etc.FFBookMarkItem
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.jayway.jsonpath.JsonPath
import com.takahome.server.p30service.bookmark.FirefoxBookmarkParserParaIfc
import com.takahome.server.p33download.user_data.bookmark.FFBKData
import com.takahome.server.p33download.user_data.bookmark.etc.ffbk_find_items_of_folder
import com.takahome.server.p33download.user_data.bookmark.etc.rnd
import kotlinx.html.*
import kotlinx.html.stream.appendHTML
import java.io.File


fun parse_ffbkOLD(cfg: FirefoxBookmarkParserParaIfc): FFBKData {

    log2_info("step16471 start parse ffbk")

    val file = cfg.firefoxBookmarkFile// File("/media/f/UDIKIB/sw_local/firefox.json")
    val jsonttt = file//.readText()

//    run {
//        val json = _jsondemo
//
//////    List<String>
////        val authors: List<String> = JsonPath.read(json, """$.store.book[*].author""")
////
////        //map
////        val authors2: List<String> = JsonPath.read(json, """${'$'}..book[?(@.price<10)]	""")
////        val authors4: List<String> =
////            JsonPath.read(json, """${'$'}..book[?(@.category<'zabc')]	""")
////        val authors5: List<String> =
////            JsonPath.read(json, """${'$'}..book[?(@.category=="fiction")].*	""")
//////    val authors3: List<String> = JsonPath.read(json, """${'$'}..book[?(@.category=fiction]	""")
////
//////    跟字符串比较 <'abc' =='abc'
//
//        logdummy()
//
//    }

//    run {
    /*
    这些类型标注很多都有问题？

    https://github.com/json-path/JsonPath

You can use && and || to combine multiple predicates [?(@.price < 10 && @.category == 'fiction')] , [?(@.category == 'reference' || @.price > 10)].
You can use ! to negate a predicate [?(!(@.price < 10 && @.category == 'fiction'))].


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


    val json = jsonttt?.readText() ?: "{}"
    val authors: List<String> by lazy {
        JsonPath.read(
            json,
            $$""" $..children[?(@.title=="ytb_202401_0480")].children.*  """.trim()
        )
    }
    val authors2: List<Map<String, Any>> by lazy {
        JsonPath.read(json, $$""" $..children[:1111]  """.trim())
    }
    val tags: List<String> by lazy { JsonPath.read(json, $$""" $..tags """.trim()) }

    val ytbas360 = ffbk_find_items_of_folder(json, "c-2024_ytb_r-0360")
    val ytbas480 = ffbk_find_items_of_folder(json, "c-2024_ytb_r-0480")
    val ytbas720 = ffbk_find_items_of_folder(json, "c-2024_ytb_r-0720")
    val ytbas1080 = ffbk_find_items_of_folder(json, "c-2024_ytb_r-1080")

    ytbas360.forEach { it.tmpInfoSet.add("R360") }
    ytbas480.forEach { it.tmpInfoSet.add("R480") }
    ytbas720.forEach { it.tmpInfoSet.add("R720") }
    ytbas1080.forEach { it.tmpInfoSet.add("R1080") }

    var ytball: List<FFBookMarkItem> = ytbas360 + ytbas480 + ytbas720 + ytbas1080

    assert(ytball.all { it.uri != null })
//    ytball = ytball.filter { it.uri != null }

    ytball.forEach { it.ytburl = it.uri }

    assert(ytball.all {
        it.uri != null && it.typeCode >= 0
    }) { "err1159 " }

    val ytballids: Set<String> = ytball.asSequence()
        .map { parseYtbItemFromStrLine(it.uri.orEmpty())?.ytbid }
        .filterNotNull()
        .toSet()


    val typecode_from_mp4 = -99

    assert(ytball.all {
        it.ytburl != null && it.uri != null && it.uri.startsWith("file:")
            .not() && (it.typeCode >= 0 || it.typeCode == typecode_from_mp4)
    }) { "err1197 " }

    ytball.forEach { it.tmpYtbItem = parseYtbItemFromStrLine((it.uri!!)) }

    ytball = ytball.filter {
        it.tmpYtbItem != null
                && it.uri!!.startsWith("https://")
                && it.tmpYtbItem!!.ytbid != null
    }


    val ytb_all_map = ytball.map { Pair(it.tmpYtbItem!!.ytbid!!, it) }.toMap()


    fun filter_tag_start(obj: FFBookMarkItem, tag: String): Boolean {
        return obj.split_tag_tokens().any { it.startsWith(tag) }
    }

    val L5: Set<FFBookMarkItem> = ytball.filter {
        filter_tag_start(it, "L-5")
                || filter_tag_start(it, "L-6")
                || filter_tag_start(it, "L-7")
    }.toSet()
    val L4: Set<FFBookMarkItem> = ytball.filter {
        filter_tag_start(it, "L-4") && it !in L5
    }.toSet()
    val L3: Set<FFBookMarkItem> = ytball.filter {
        filter_tag_start(it, "L-3") && it !in L5 && it !in L4
    }.toSet()
    val L2: Set<FFBookMarkItem> = ytball.filter {
        it !in L5 && it !in L4 && it !in L3
    }.toSet()

    L5.forEach { it.tmpInfoSet.add("L5") }
    L4.forEach { it.tmpInfoSet.add("L4") }
    L3.forEach { it.tmpInfoSet.add("L3") }
    L2.forEach { it.tmpInfoSet.add("L2") }


    fun f_html(bmis: Sequence<FFBookMarkItem>): String {
        /*
https://stackoverflow.com/questions/73509811/how-do-i-provide-a-page-template-in-kotlinx-html

https://ktor.io/docs/server-html-dsl.html

         */
        val sb = StringBuilder()
        val tagConsumer = sb.appendHTML()

        with(tagConsumer) {
            html {
                body {

                    bmis.forEach { bmi ->
                        val bstr = JSON.toJSONString(bmi).trimToSingleLine()
                        val astr = listOf(
                            bmi.uri.orEmpty(),
                            bmi.tags.orEmpty(),
                            bmi.title.orEmpty()
                        ).joinToString(", ")
                        val cstr = listOf(
                            "[${bmi.tmpIdx}]",
                            bmi.tags.orEmpty(),
                            bmi.title.orEmpty()
                        ).joinToString(", ")

                        div {
//                                blank makes url opened in new tab
                            h3 { a(href = bmi.uri, target = "_blank") { +cstr } }
                            div { +bmi.uri.orEmpty() }
                            div { +astr }
                            div { +bstr }
                        }
                    }
                }


            }
        }

        return sb.toString()
    }


    fun writetojson(a: Sequence<FFBookMarkItem>, file: File): File {
        file.outputStream().bufferedWriter().use { ow ->
            ow.write(f_html(a))
        }
        log2_info("write file $file")
        return file
    }

    val wdir: File by lazy { cfg.personalWorkDir!! }

    fun Collection<FFBookMarkItem>.randomSort(): List<FFBookMarkItem> {
        val lr = this.onEach { it.tmpIdx = rnd.nextInt() }
            .sortedBy { it.tmpIdx }
            .mapIndexed { idx, bmi -> bmi.tmpIdx = idx; bmi }
        return lr

    }


    if (cfg.personalWorkDir != null) {

        run {
            val lr = L5.randomSort()
            val file = writetojson(lr.asSequence(), File(wdir, "L5files.html"))
        }

        run {
            val lr = L4.randomSort()
            val file = writetojson(lr.asSequence(), File(wdir, "L4files.html"))
        }

        run {
            val lr = L3.randomSort()
            val file = writetojson(lr.asSequence(), File(wdir, "L3files.html"))
        }

        run {
            val lr = L2.randomSort()
            val file = writetojson(lr.asSequence(), File(wdir, "L2files.html"))
        }
    }

//    do_nothing()

    val allset: Set<FFBookMarkItem> = ytball.toSet()

    val data = FFBKData(
        all = ytball,
        L5bks = L5,
        L4bks = L4,
        L3bks = L3,
        L2bks = L2,
        Res480bks = ytbas480.toSet().intersect(allset),
        Res720bks = ytbas720.toSet().intersect(allset),
        Res1080bks = ytbas1080.toSet().intersect(allset),
//        ResEtcbks = setOf(),
    )

    data.apply {
        ResEtcbks = allset - Res480bks - Res720bks - Res1080bks
    }

    log2_info("step10302 ffbk result. all:${data.all.size}")

    return data


}

