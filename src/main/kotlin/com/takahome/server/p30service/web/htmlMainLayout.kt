package com.takahome.server.p30service.web

import com.dkn.common.acommon.ktx_json_pretty
import com.dkn.common.acommon.trimToSingleLine
import com.dkn.common.acommon.ytb.ClientPageContext
import com.dkn.common.acommon.ytb.appCommon
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.web.VideoServer.PRE
import com.takahome.server.p30service.web.compo.generalBottomLinks
import com.takahome.server.p30service.web.compo._script_tag_stop_other_videosOLD
import com.takahome.server.p30service.web.html.GenCtxIfc
import com.takahome.server.p30service.web.html.js_functionsOLD
import com.takahome.server.p35parser.etc.PrintJvmEncoding
import com.takahome.server.p35parser.toUtf8Path
import com.takahome.server.script.IPlugin
import io.javalin.Javalin
import io.javalin.http.Context
import io.javalin.http.Handler
import kotlinx.html.*
import kotlinx.html.stream.appendHTML
import kotlinx.html.stream.createHTML
import java.io.File
import java.nio.file.Files
import java.util.*
import kotlin.io.path.exists


// 自定义扩展函数：同时注册 GET 和 POST
fun Javalin.getAndPost(path: String, handler: Handler): Javalin {

    val path = when {
        PRE.isNotEmpty() && !path.startsWith(PRE) -> "$PRE$path"
        else -> path
    }
    this.get(path, handler)
    this.post(path, handler)
    return this
}

// 扩展 Javalin Context，支持直接渲染 Kotlin HTML DSL
fun Context.htmlDsl(block: HTML.() -> Unit) {
    val htmlContent = buildString {
        append("<!DOCTYPE html>\n")
        appendHTML().html(block = block)
    }
    this.contentType("text/html; charset=utf-8")
        .result(htmlContent)
}


fun test_createEncodedBody(): String {
    val innerHtml = createHTML().apply {
        h1 {
            +"Hello World"
        }

        div {
            +"你好世界"
        }

        a(href = "/test") {
            +"测试链接"
        }
    }.finalize()

    return Base64.getEncoder()
        .encodeToString(innerHtml.toByteArray(Charsets.UTF_8))
}


val ytb_html_video_style by lazy {
    """
max-width: 666px;
max-height: 333px;
width: auto;
height: auto;
    
""".trimIndent().trim().trimToSingleLine(sep = "")
}

// 定义一个通用的 HTML 页面模板组件
@Suppress("LocalVariableName")
fun HTML.mainLayout(
    pageTitle: String,
    encodedInDiv: Boolean,
    pubflag: Boolean = false,
    content: DIV.() -> Unit
) {
    /*
    对kotlinx.html中的body进行定制， 将其中的所有innerhtml进行base64编码 生成一个文本字符串存储在body中。
     */
    val _add_DecodedDiv_EventListener_setupVideo: Boolean = false

    val pageTitle2 = "$pageTitle (${appEnvInstance})"

    val pctxPara by lazy {
        val pctx = ClientPageContext(
            cats = IPlugin._default.searchTemplates()
        )
        val jstr = ktx_json_pretty.encodeToString(pctx)
        //方便简单的传递给客户端js处理。
        jstr.toBase64Str()
    }


    val ctt: String = run {
        val mainInnerHtml = createHTML().div {
            content()
        }

        mainInnerHtml.let {
            var ctt = it.trim()
            ATAssert(ctt.startsWith("<div") && ctt.endsWith("</div>")) { "err55146" }
            val Lleft = "<div>".length
            val Lright = "</div>".length
            ctt = ctt.drop(Lleft).dropLast(Lright)
            if (encodedInDiv) {
                appCommon.cutils.encode_myspecial(ctt)
            } else {
                ctt
            }
        }
    }

    lang = "zh-CN"

    head {

        meta { charset = "UTF-8" }
        meta(
            name = "viewport",
            content = "width=device-width, initial-scale=1"
        ) { }




        link {
            rel = "icon"
            href = "/takahome/public/static/icons/favicon.svg"
            type = "image/svg+xml"
        }

        link {
            rel = "stylesheet"
//            href = "https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css"
            href = "https://cdn.staticfile.net/twitter-bootstrap/5.3.3/css/bootstrap.min.css"
        }


        link {
            rel = "stylesheet"
            href = "/takahome/public/static/style.css"
        }

        link {
            rel = "stylesheet"
            href = "/takahome/public/static/style_b.css"
        }

        title(pageTitle2)

        if (false) {
            style {
                unsafe {
                    +"""
                        """.trimIndent()

                    raw(
                        """
                        """.trimIndent()
                    )

                }
            }
        }

        // 引入 HTMX 及其 SSE 扩展 暂时sse功能没有使用到。
//        script { src = "https://unpkg.com/htmx.org@2.0.10" }
        script { src = "${appCommon.routes.url_takahome_static()}/htmx.org@2.0.10/htmx.min.js" }
        script { src = "https://unpkg.com/htmx.org@2.0.10/dist/ext/sse.js" }

//        script { src = "https://cdn.jsdelivr.net/npm/spark-md5@3.0.2/spark-md5.min.js" }
        script { src = "https://registry.npmmirror.com/spark-md5/3.0.2/files/spark-md5.min.js" }

        script(type = "module") { src = appCommon.routes.js_myplayer_url() }

        if (false) {
            //代码已经拷贝到js库中
            unsafe {
                raw(_script_tag_stop_other_videosOLD)
            }
        }

        script(type = "module") {
            unsafe {

                +(
                        """
;
//这些名称需要在index.ts中export
import {test_all,myapp_curr,setupMedia,setupTemplatePicker,client_page_context} from "${appCommon.routes.js_myplayer_url()}";

myapp_curr();

client_page_context("$pctxPara");

async function app_init(){
    await test_all();
    await setupMedia();
    setupTemplatePicker();
    
}

document.addEventListener("DOMContentLoaded", async () => {
    await app_init();
});            

;
                """.trimIndent().toSingleLineJS()
                        )

            }
        }

        script {
            unsafe {
                if (false) {
                    raw(
                        js_functionsOLD(
                            pubflag = pubflag,
                            add_LoadedEventListener_specialDivs = true,
                            _add_DecodedDiv_EventListener_setupVideo,
                        )
                    )

                    +(
                            """
                ;
                ;
                """.trimIndent()
                            )
                }
            }
        }

    }

    body {
        /*

<div class="container">
    <div class="row">
      <aside class="col-12 col-md-3">
        <!-- 左侧菜单 -->
      </aside>

      <com.takahome.installer.main class="col-12 col-md-9">
      </com.takahome.installer.main>
    </div>
  </div>
         */

        val VER = 1
        when (VER) {


            1 -> {
                /*
                如果你的目标其实是视频在桌面最多 666×333，手机则自动缩小，同时始终严格居中，那么可以直接用：
                 */
                main(classes = "video-com.takahome.installer.main") {
                    div(classes = if (encodedInDiv) "myspecial" else "") {
                        unsafe {
                            raw(ctt)
                        }
                    }
                }

            }

            0 -> {
                div(classes = "container container px-0 px-md-3 ") {
                    div(classes = "row mx-0") {
                        aside(classes = "col-12 col-md-3") {
                            //左侧菜单
                        }
                        main(classes = "col-12 col-md-9") {

                            div(classes = if (encodedInDiv) "myspecial" else "") {

                                unsafe {
                                    raw(ctt)
                                }

                            }
                        }
                    }
                }

            }

            else -> AT3.never()
        }

    }
}


fun f_gen_videos_index_first(root: File) {
    val htmlContent = buildString {
        append("<!DOCTYPE html>\n")
        appendHTML().html {
            mainLayout(pageTitle = "pagetitle", encodedInDiv = false) {
                h1 { +"some info" }

                unsafe {
                    +generalBottomLinks(GenCtxIfc.all_false_a)
                }
            }
        }
    }

    File(root, "index.html").writeText(htmlContent)


}


fun f_create_softlink(lkf: File, lktarget: File) {
    val lkpath = lkf.absolutePath// "${lk.linkParent}/${lk.linkName}"

//        val lkp = lk.linkParent.toFile().makedirs_if_not_exist()
//        val lkname = PathUtils.sanitizeFilename(lk.linkName)

    runCatching {
        val lkpath2 = lkpath.toUtf8Path()
        if (!lkpath2.exists()) {
            Files.createSymbolicLink(lkpath2, lktarget.absolutePath.toUtf8Path())
        }

    }.onFailure { t ->
        /*
        路径str
        str.toByteArray(utf-8).toHexString()产生的结果是 2f7974625f766964656f2f5f746d702f776f726b2f504c697374e58886e7b1bbe58897e8a1a82f5a5f4554435f4f74686572732f576f726c6420486973746f727920426f6f6b20436c7562205265636f6d6d656e646174696f6e735b504c44514d31357679466f4f544d5154446f7473586c38336769724b42655054494e5d2f74742d54656e20486973746f727920426f6f6b7320546f20526561642057697468204d6520696e20323032365f732d383534783438305f75642d32303236303133305b55437a6d493243456e624b713079737754707164516679675d5b6667514867786b742d6d595d2e6d7034
        那么str中异常的字符是什么呢？ PathUtils.sanitizeFilename函数似乎无法去掉这些非法字符？

        2026-08-01 22:15:21,554 INFO -- file.encoding    : UTF-8
        2026-08-01 22:15:21,555 INFO -- sun.jnu.encoding : UTF-8
        2026-08-01 22:15:21,555 INFO -- Default Charset  : UTF-8

         */

        val lkphex = lkpath.toByteArray().toHexString()
        appLogger.error("err56015 $lkpath")
        appLogger.error("err66101 $lkphex")
        PrintJvmEncoding.print_envs()
        appLogger.error(null, t)

    }
}