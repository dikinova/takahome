package com.takahome.server.p30service.web

//import com.takahome.server.p35parser.solr.test.ISearchResultBase
import com.dkn.common.acommon.splitLinesSimple2025aTextPreprocessor
import com.dkn.common.acommon.ytb.appCommon
import com.dkn.common.acommon.ytb.base64_encode_str
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.p30service.web.compo.general_bottom_links
import com.takahome.server.p30service.web.html.IPublicFlag
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.repo.YtbRepoBag2026
import com.takahome.server.p35parser.SearchDemoStr
import com.takahome.server.p35parser.meili.app_meili_search_service
import com.takahome.server.p35parser.solr.SearchResultBaseIfc
import io.javalin.http.Context
import kotlinx.html.*

//import kotlinx.html.*


/**
 * 使用 kotlinx.html 渲染 index 页面
 */
fun renderSearchPage(ctx: Context, pubflag: Boolean) {

    val ttprefix = if (pubflag) "public" else ""
    val titleStr = "${ttprefix} Search Videos".trim()

    ctx.htmlDsl {
        mainLayout(
            pageTitle = titleStr,
            encodedInDiv = false,
        ) {
            h2 { +titleStr }


            val app_search_textarea_ID = appCommon.routes.app_search_textarea_ID
            val ResultDiv_ID = "result-box"

            val queryName = "query"

            form(classes = "search") {
//                    attributes["hx-post"] = "/search"
                // 直接将服务端返回的 HTML 替换到 #result-box 中
                attributes["hx-target"] = "#$ResultDiv_ID"
                attributes["hx-swap"] = "innerHTML"

                textArea {
                    id = app_search_textarea_ID
                    name = queryName
                }

                div(classes = "search-btns-1") {
                    // 按钮 1：执行基本搜索
                    if (!pubflag) {
                        button(type = ButtonType.submit) {
                            attributes["hx-post"] = "./search/basic"
                            +"基本搜索"
                        }
                    }

                    /*
                    htmx注册hbutton的事件的时候，能否达成这样的效果：hx-post之后，将返回结果字符串使用自定义函数进行转换，然后再设置为某个tag的innerHTML

                    htmx使用中 希望某个button是搜索功能 在点击之后 在界面上弹出 提示词并等待服务端返回 再去掉提示词 应该怎么做

                     */

                    button(type = ButtonType.submit, classes = "btn-loading") {
                        attributes["hx-post"] = "./search/basic_meili"
                        // 可以显式指定 hx-indicator，不指定时默认绑定当前按钮
                        attributes["hx-indicator"] = "#search-loading"
                        span(classes = "btn-text") { +"开始搜索" }
                        span(classes = "btn-spinner") {} // 用于显示旋转图标
                    }


                    // 按钮 2：执行高级搜索
                    if (!pubflag) {

                        button(type = ButtonType.submit) {
                            attributes["hx-post"] = "./search/advanced"
                            +"高级搜索"
                        }
                    }

                    button(type = ButtonType.button) {
                        id = appCommon.routes.app_search_tplbtn_ID
                        +"搜索模板"
                    }

                }


                div(classes = "htmx-indicator search-loading") {
                    id = "search-loading"
                    if (false) {
                        +"正在搜索 请稍候"
                    }

                    if (true) {
                        div(classes = "fs-3") {
                            +"正在搜索 请稍候"
                        }
                    }


                }

            }
            //这个kotlinx.html实现的页面。希望form中有多个提交按钮，第一个提交执行基本搜索 第二个提交执行高级搜索 应该如何做

            val my_btn_b_ID = "my-button"

            if (!pubflag) {

                div(classes = "search-btns-2") {
                    val demo1 = SearchDemoStr.demo01
                    // 填充预设内容的按钮
                    button(type = ButtonType.button) {
                        onClick = "document.getElementById('$app_search_textarea_ID').value = `$demo1`;"
                        +"填充示例关键词a"
                    }

                    /*
                    此处有将多行文本传给js代码的常用方法 通过base64编码传给js。
                    // 1. 准备你的多行文本（可以包含任意换行、引号、标签等）
                    // 2. 将文本转为 Base64 字符串 保存到 data-payload
                    */
                    button(type = ButtonType.button) {
                        id = my_btn_b_ID
                        attributes["data-payload"] = demo1.toBase64Str()
                        +"填充示例关键词b"
                    }


                    // （可选）清空内容的按钮
                    button(type = ButtonType.button) {
                        onClick = "document.getElementById('$app_search_textarea_ID').value = '';"
                        +"清空内容"
                    }

                }
            }

            // 紧跟在 button 之后完全没有问题
            script(type = "module") {
                unsafe {
                    +"""
                                
                        import { test_all, myapp_curr,setupMedia,handle_search_query} from "${appCommon.routes.js_myplayer_url()}";
                        
                        function init_search(){
                                                            
                            const btnb=document.getElementById('$my_btn_b_ID');
                            if(btnb){
                                btnb.addEventListener('click', function() {
                                    const data = this.dataset.payload;
                                    const text = decodeURIComponent(escape(atob(data)));
                                    document.getElementById('$app_search_textarea_ID').value = text;
                                });
                            }
                            
                            htmx.on("htmx:afterSettle", function (event) {
                                console.log("step47717");
                                setupMedia();
                            });             
                                              
                            htmx.on("htmx:configRequest", function (event) {
                                console.log("step20500");
                                handle_search_query(event);
                            });     
                                                                          
                        };
                        
                        document.addEventListener("DOMContentLoaded", async () => {
                            init_search();
                        });                              
                             
                                                        
                                """.trimIndent().toSingleLineJS()

                    raw(
                        """
                                """.trimIndent()
                    )
                }


            }


            div(classes = "search-output") {
                id = ResultDiv_ID
                p { +"等待提交搜索..." }
            }

            div(classes = "bottom") {

                unsafe {
                    +general_bottom_links(object : IPublicFlag {
                        override val public_flag: Boolean = pubflag
                    }
                    )
                }

            }


        }


        if (false) {
            lang = "zh-CN"
            head {
                meta { charset = "UTF-8" }
                title { +titleStr }

                // 引入 HTMX 及其 SSE 扩展 暂时sse功能没有使用到。
                script { src = "https://unpkg.com/htmx.org@2.0.10" }
                script { src = "https://unpkg.com/htmx.org@2.0.10/dist/ext/sse.js" }

                if (false) {
                    /*
                    <!-- 2. 引入 Plyr 的脚本 -->
                    <script src="https://cdn.plyr.io/3.7.8/plyr.polyfilled.js"></script>
                     */
                    script { src = "https://cdn.plyr.io/3.7.8/plyr.polyfilled.js" }
                    //                <!-- 1. 引入 Plyr 的样式文件 -->
                    //                <link rel="stylesheet" href="https://cdn.plyr.io/3.7.8/plyr.css" />

                    link {
                        rel = "stylesheet"
                        href = "https://cdn.plyr.io/3.7.8/plyr.css"
                    }

                    /*
                    <script>
                            // 3. 初始化播放器并配置倍速菜单
                            const player = new Plyr('#player', {
                                // 设置菜单中包含的项
                                settings: ['speed', 'loop'],
                                // 自定义倍速选项
                                speed: {
                                    selected: 1,
                                    options: [0.5, 0.75, 1, 1.25, 1.5, 2]
                                }
                            });
                        </script>

                     */
                }


                style {
                    unsafe {
                        // max-width: 600px
                        +"""
                        body { font-family: sans-serif; max-width: none; margin: 40px auto; padding: 0 20px; }

                        """.trimIndent()

                        +"""
                        textarea { width: 100%; height: 100px; box-sizing: border-box; margin-bottom: 10px; }
                        button { padding: 8px 16px; cursor: pointer; }
                        #result-box { margin-top: 20px; padding: 15px; border: 1px dashed #ccc; min-height: 80px; }
                        """.trimIndent()
                    }
                }
            }
        }


    }
}

fun String.toSingleLineJS(): String {
    return this.trim()
        .splitLinesSimple2025aTextPreprocessor()
//        .lines()
//        .map { it.trim() }
        .joinToString("")
}


fun basic_simple_search(q: String): Sequence<YtbMetaJson> {
    /*
    如果只有一行 并且
     */
    val rserv = appCtx.repo_service_old

    /*
    将查询字符串用空格分开
     */
    val ps = q.trim().split("""[\s]+""".toRegex())
        .filter { it.trim().isNotBlank() }
        .distinct()

    appLogger.info("step25806 ps ${ps.joinToString(",")}")

    fun fymj_ok(q: String, ymj: YtbMetaJson): Boolean {
        val idok = q in ymj.yvid!!
        val ttok by lazy { q in ymj.ytb_info_json!!.title.orEmpty() }
        val chanok by lazy { q in ymj.ytb_info_json!!.channel.orEmpty() }
        val descok by lazy { q in ymj.ytb_info_json!!.description.orEmpty() }

        val mp4file by lazy { appCtx.repo_service_old.file_mp4(ymj.yvid.toYtbIdJava()) }

        /*
        在全部路径中查找 而不仅仅是文件名称
         */
        val fileok by lazy { q in (mp4file?.absolutePath ?: "") }
        return idok || ttok || descok || chanok || fileok
    }

    fun frbag(rbag: YtbRepoBag2026): Sequence<YtbMetaJson> {
        return rbag.yvidToMetaJsonMap.values.asSequence()
            .filter { ymj ->
                val oka = ps.all { q -> fymj_ok(q, ymj) }
                oka
            }
    }

    return sequenceOf(rserv.save_bag, rserv.repos_bag)
        .flatMap { frbag(it) }
}


interface SearchServiceForUiIfc {
    fun search(q: String, pubFlag: Boolean, maxRows: Int): SearchResultBaseIfc
}


fun basic_meili_search(q: String, pubflag: Boolean): Sequence<YtbMetaJson> {
    /*

    如果只有一行 并且

直接将查询请求传送到 meili-search



     */
//    val rserv = app_ctx.repo_service_old
    val mlss = app_meili_search_service

    /*
    将查询字符串用空格分开
     */
//    val ps = q.trim().split("""[\s]+""".toRegex())
//        .filter { it.trim().isNotBlank() }
//        .distinct()


    val limit = if (pubflag) appPara.search_page_max_lmt_public else appPara.search_page_max_lmt
    val yvdocs = mlss.searchVideos(q, limit = limit)
    return yvdocs.map { it.meta_json }.asSequence()

}


fun String.toBase64Str() = base64_encode_str(this)

fun StringBuilder.appendDoctypeHtml() = append("<!DOCTYPE html>\n")


/*

使用kotlinx.html中 对于button的onclick事件 希望设置一个多行文本到某个textarea 应该如何写

如何在html页面中播放mp4 并且有多种完善的功能 包括play speed等等调节

将markdown转换为html
pandoc
grip




 */