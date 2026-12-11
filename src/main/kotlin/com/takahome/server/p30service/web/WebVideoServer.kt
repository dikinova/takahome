@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p30service.web

import com.dkn.common.acommon.AtSys
import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.NN
import com.dkn.common.acommon.ytb.VideoServerRoutes
import com.dkn.dkmp.ytb.ext_webp
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.jcommon.logging.ErrorCollector
import com.takahome.server.jcommon.logging.ErrorCollector.Companion.getErrorCollector
import com.takahome.server.p30service.CommonServiceIfc
import com.takahome.server.p30service.YvTotalReport
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.web.compo.general_bottom_links
import com.takahome.server.p30service.web.etc.fdemo_main
import com.takahome.server.p30service.web.etc.route_api_counter
import com.takahome.server.p30service.web.html.GenCtxIfc
import com.takahome.server.p30service.web.html.IPublicFlag
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.config.AppConfigJson
import com.takahome.server.p33download.jobs.ReportState
import io.javalin.Javalin
import io.javalin.http.Context
import io.javalin.http.Handler
import kotlinx.html.div
import kotlinx.html.h1
import kotlinx.html.unsafe
import java.io.File
import kotlin.concurrent.atomics.ExperimentalAtomicApi


object VideoServer : VideoServerRoutes() {
    @JvmStatic
    fun main(args: Array<String>) {
        fdemo_main()
    }

    val cserv by lazy { CommonServiceIfc.current }


    val server_port by lazy { appPara.web_server_port }


    val takahome_ws_url_prefix by lazy {
//        "$app_nginx_ip_port$PRE"
        "$PRE"
    }

    val alist_ws_url_prefix by lazy {
//        "$app_nginx_ip_port/alist"
        "/alist"
    }
    val nginx_ws_url_prefix by lazy { "/nginx" }

    val DemoWebPFile by lazy {
        val DemoId = "vrwN9hZHRJs".toYtbIdJava()
        val rserv = appCtx.repo_service_old
        val mp4file = rserv.file_mp4(DemoId).NN("err48498")
        val webp = mp4file.parentFile.findSmallWebp().NN("err47403")
        webp
    }


    fun register_routes(app: Javalin) {
        /*
        /api/v1/ytb/video/xxxxxx.mp4

        Javalin添加支持get 和post的handler 如何写

         */
        // 绑定接口与路由


        app.getAndPost("$PRE/hello", Handler { ctx: Context ->
            if (false) {
                //这是客户端重定向
                ctx.redirect("$PRE/public/hello")
            }
            //这是服务端重定向
            ctx.req().getRequestDispatcher("$PRE/public/hello")
                .forward(ctx.req(), ctx.res())
        })



        app.getAndPost("$PRE/public/hello", Handler { ctx: Context ->
            /*

            public接口。已经公开发布到互联网。不能发布任何重要数据。
            要求非常轻量 可以频繁调用

            可以提供一个更丰富的格式的接口，比如html格式的。可以有多个版本。为了保证其稳定性。


             */
            val ms = AtSys_now_ms
            val msgaa = ("ALLOK Hello $ms 大家好")

            val VER = 2
            when (VER) {

                2 -> {

                    val pf = GenCtxIfc.all_false_a

                    ctx.htmlDsl {

                        mainLayout(
                            pageTitle = "hello",
                            encodedInDiv = false,
                        ) {
                            if (true) {
                                //title可能产生敏感词。暂时没有使用。
                                h1 { +"hello" }

                            }


                            div { +msgaa }


                            div(classes = "bottom") {
                                unsafe {
                                    +general_bottom_links(pf)
                                }
                            }


                        }
                    }


                }

                1 -> {

                    ctx.set_ContentType_txt_plain_utf8()
                    ctx.result(msgaa)
                }

                else -> error("err16550")
            }

        })

        app.getAndPost("$PRE/ping", Handler { ctx: Context ->
//            ctx.redirect("$PRE/public/api/ping")
            ctx.req().getRequestDispatcher("$PRE/public/api/ping")
                .forward(ctx.req(), ctx.res())
        })
        app.getAndPost("$PRE/public/api/ping", Handler { ctx: Context ->
            /*
            要求非常轻量 可以频繁调用
            docker用来检测。
             */
            val ms = AtSys.fepochMS()
            val inst = appEnvInstance
            ctx.set_ContentType_txt_plain_utf8()
            ctx.result("pong $inst $ms ${AT3.dt_str_simple_a}")
        })

        app.getAndPost("$PRE/api/report", Handler { ctx: Context ->
            /*
            做一些总体状态的计算
            这个接口也会有公开的版本。方便外部访问。
             */
            route_api_report(ctx, gctx = GenCtxIfc.all_false_a)
        })

        app.getAndPost("$PRE/public/api/report", Handler { ctx: Context ->
            route_api_report(ctx, gctx = object : IPublicFlag {
                override val public_flag: Boolean = true
            })
        })



        app.getAndPost("$PRE/api/info", Handler { ctx: Context ->
            /*
            这是提供一个json接口。方便自动化工具检测状态。

            做一些总体状态的计算
            这个接口也会有公开的版本。方便外部访问。
             */

            val formatEnv = ctx.queryParam("format") == "env"

            val envMap = System.getenv().entries.asSequence()
                .filter {
                    it.key.startsWith("TKH_")
                            && !it.key.contains("password", ignoreCase = true)
                }
                .associate { it.key to it.value }

            val ec = getErrorCollector()

            val _appPara: AppConfigJson? = runCatching {
                appPara.copyNoPassword()
            }
                .onFailure { t ->
                    val msg = "err55449 read para error. ${t.localizedMessage}"
                    appLogger.error(msg)
                }.getOrNull()

            val report: YvTotalReport = cserv.report()//.toJsonStringPretty_fastjson2()

            val resp = WebApiInfoResponse(
                success = true,
                ctimeStr = AT3.dt_str_simple_a,
                message = "OK",
                ms = AtSys_now_ms,
                runLevel = appCtx.runLevel.load(),
                env = envMap,
                recordLogError = AT2.recordGetValue(AT2.RecordLogError),
                errCnt = ErrorCollector.totalError.get(),
                errLast = ErrorCollector.getRecentErrorsLast(n = 5).map { it.message },
                errStatistics = ErrorCollector.getStatistics(),
                warnCnt = ErrorCollector.totalWarn.get(),
                report = report,
                appPara = _appPara,
                recordInfoStr = ReportState.curr.report_ctt.trim().lines(),
            )

            when {
                formatEnv -> {
                    /*
                    api/info?format=env 获取简单的键值对的文本。方便脚本解析和处理。
                     */
                    ctx.set_ContentType_txt_plain_utf8()
                    val msg = """
                    runLevel=${appCtx.runLevel.load()}
                    ctimeStr=${AT3.dt_str_simple_a}
                    errCnt=${ErrorCollector.totalError.get()}
                    warnCnt=${ErrorCollector.totalWarn.get()}
                    """.trimIndent().trim()
                    ctx.result(msg)
                }

                else -> ctx.json(resp)
            }

        })


        route_search_page(app)

        route_api_counter(app)

        app.getAndPost(yv_video_url("{yvid}"), { route_video_mp4(it) })


        run {
            /*
            这两个url 路由mapping是有交集的。
            mpd的特殊一些 写在前面
            segment写在后面
             */
            app.getAndPost(
                yv_video_url_public(yvid = "{yvid}", action = "{action}"),
                { route_video_mpd_public(it) })

            app.getAndPost(
                yv_m4s_url_public(yvid = "{yvid}", segment = "{segment}", action = "{action}"),
                { route_m4s_venc_public(it) })
        }


        app.getAndPost(yv_image_url("{yvid}"), { route_video_webp(it) })

        app.getAndPost(yv_image_url_public("{yvid}"), { route_video_webp(it, encodedFlag = true) })

        app.getAndPost(yv_page_video("{yvid}"), { route_video_html(it) })

        app.getAndPost(yv_page_video_public("{yvid}"), { route_video_html(it, pubFlag = true) })

        val _root = if (PRE.isEmpty()) "/" else PRE
        // 访问 / 重定向到 /search (默认发送 302 Found) 这是客户端重定向（也叫 HTTP 重定向）。
        app.get(_root, { ctx -> ctx.redirect("${takahome_ws_url_prefix}/search") })

    }


}

fun Context.set_ContentType_txt_plain_utf8() {
    val ctx = this
    ctx.contentType("text/plain; charset=UTF-8")

}

//private val app_nginx_ip_port by lazy {
//    AT3.unsupported()
////    System.getenv("PORT")
//
//    "http://${appPara.nginx_ip()}:${appPara.nginx_port()}"
//}

fun File.findSmallWebp(): File? {
    val webp = this.listFilesAsList()
        .filter { it.name.endsWith(ext_webp) }
        .sortedBy { it.length() }
        .firstOrNull()

    return webp

}

/*
用nginx做代理 将请求数据转发到java应用 获取mp4文件资源。
这种情况 如何禁止nginx使用缓存 直接读取应用中的文件数据 而不是将mp4文件全部缓存到nginx中 再发送给客户端
*/