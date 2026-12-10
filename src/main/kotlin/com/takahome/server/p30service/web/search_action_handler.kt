package com.takahome.server.p30service.web

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.ytb.VideoActionType
import com.dkn.common.acommon.ytb.appCommon
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.YtbIdSimple
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.dkn.jvm.ytbtool.toYtbIdSimple
import com.takahome.server.p30service.web.compo.IMetaJsonData
import com.takahome.server.p30service.web.compo.compo_video_card
import com.takahome.server.p30service.web.html.GenCtxIfc
import com.takahome.server.p33download.appPara
import com.takahome.server.p35parser.WebService2
import com.takahome.server.p35parser.solr.SolrSearchServiceForUi

import io.javalin.http.Context
import kotlinx.html.*
import kotlinx.html.stream.createHTML
import kotlin.time.Duration.Companion.milliseconds

fun search_action_handler(ctx: Context, pubflag: Boolean) {
    /*
        不同的提交按钮 采用不同的搜索方式。
        简单搜索
        高级搜索。

         */
    fun _println(s: String) = appLogger.debug(s)


    var queryText = ctx.formParam("query") ?: ""
    val action = ctx.pathParam("action")

    if (queryText.isNotEmpty()) {
        queryText = appCommon.cutils.decode_myspecial(queryText)
    }

    val queryId = System.currentTimeMillis().toString()

    val webs = WebService2.curr

    _println("step52263 search $queryText")

    var match_cnt = 0
    var rows_cnt = 0

    val lmtN = appPara.search_page_max_lmt

    val startms = AtSys_now_ms

    val gctx = object : GenCtxIfc {
        override val public_flag: Boolean = pubflag
        override val load_video: Boolean = false
        override val action: VideoActionType
            get() = VideoActionType.video
    }

    var ctts: String
    when {
        action == "basic" -> {
            val N = lmtN
            val ymjs = basic_simple_search(queryText).take(N).toList()
            match_cnt = ymjs.size
            ctts = ymjs.map { ymj ->
                compo_video_card(ymj.yvid!!.toYtbIdJava(), gctx)
            }
                .joinToString("\n")
        }

        action == "basic_meili" -> {
            val N = lmtN
            lateinit var ymjs: List<YtbMetaJson>// = basic_meili_search(queryText, pubflag).take(N).toList()

            val VER = 1
            when (VER) {
                1 -> {
                    val sresult = SolrSearchServiceForUi.search(
                        q = queryText,
                        pubFlag = pubflag,
                        maxRows = N
                    )
                    ymjs = sresult.video_seq.toList()

                    match_cnt = sresult.numFound
                    rows_cnt = sresult.rsize

                }

                0 -> {
                    ymjs = basic_meili_search(queryText, pubflag).take(N).toList()
                    match_cnt = ymjs.size
                }

                else -> AT3.never()
            }

            val mjdata = object : IMetaJsonData {
                val ymjsMap = ymjs.associateBy { it.yvid!!.toYtbIdSimple() }
                override fun metaJsonOfYvid(yvid: YtbIdSimple): YtbMetaJson? {
                    return ymjsMap[yvid]
                }
            }

            val gctx = object : GenCtxIfc {
                override val public_flag: Boolean = pubflag
                override val load_video: Boolean = false
                override val action: VideoActionType = VideoActionType.video
                override val metaJsonData: IMetaJsonData? = mjdata
            }

            ctts = ymjs.map { ymj ->
                compo_video_card(ymj.yvid!!.toYtbIdJava(), gctx)
            }
                .joinToString("\n")
        }

        action == "advanced" -> {
            val N = lmtN
            val ymjs: List<YtbMetaJson> = webs.query_videos(queryText)
            match_cnt = ymjs.size
            ctts = ymjs.map { ymj ->
                compo_video_card(ymj.yvid!!.toYtbIdJava(), gctx)
            }
                .joinToString("\n")
        }

        else -> AT3.never("err74103 $action")
    }


    // 使用 Kotlin HTML DSL 生成查询结果片段
    val htmlCtt: String = createHTML()
        .div(classes = "search-result") {
            strong { +"查询结果 (ID: $queryId):" }
            p { +(queryText.ifBlank { "（提交内容为空）" }) }
            small {
                style = "color: #666;"
                +("time: ${(AtSys_now_ms - startms).milliseconds} " +
                        "match:${match_cnt} " +
                        "rows:${rows_cnt}"
                        )
            }

            unsafe {
                raw(ctts)//  ctts
            }
        }
    ATAssert(htmlCtt.trim().endsWith("</div>")) { "err45471 ${htmlCtt.takeLast(20)}" }

    val enc = appPara.dev_para_http_transfer_encoded

    // 使用 Kotlin HTML DSL 生成查询结果片段
    val resultHtml: String = createHTML()
        .div(classes = if (enc) "myspecial" else "") {
            unsafe {
                raw(if (enc) appCommon.cutils.encode_myspecial(htmlCtt) else htmlCtt)
            }
        }

    if (true) {
        // 直接在 POST 响应中返回 HTML 片段，无需经过 SSE
        ctx.contentType("text/html; charset=utf-8")
        ctx.result(resultHtml)
    }

}