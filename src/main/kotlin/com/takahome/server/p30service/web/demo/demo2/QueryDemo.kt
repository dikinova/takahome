package com.takahome.server.p30service.web.demo.demo2

import com.dkn.jvm.dcommon.AT3
import io.javalin.Javalin
import io.javalin.http.Context
import io.javalin.http.sse.SseClient
import kotlinx.html.*
import kotlinx.html.stream.appendHTML
import java.time.LocalTime
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

// 模拟数据库/存储，保存查询结果 (QueryId -> QueryResult HTML)
val queryStore = ConcurrentHashMap<String, String>()

// 保存连接的 SSE 客户端集合
val sseClients = CopyOnWriteArrayList<SseClient>()

fun _println(s: String) = println("${AT3.dt_datetime_str_logger()} $s")


// 建立一个定时器用于发送心跳包
val scheduler = Executors.newScheduledThreadPool(1)

fun setupSse(app: Javalin) {
    // 每 15 秒给所有在线客户端发送一次心跳，防止连接超时断开
    scheduler.scheduleAtFixedRate({
        sseClients.forEach { client ->
            try {
                // 发送纯注释（SSE 规范中以 : 开头的行会被浏览器忽略，仅用于维持长连接）
                client.sendComment("ping")
            } catch (e: Exception) {
                // 发送失败说明客户端已断开，做清理
                _println(e.toString())
                sseClients.remove(client)
            }
        }
    }, 11, 11, TimeUnit.SECONDS)

}

fun main() {


    val app = Javalin.create().start(7000)

    // 1. 首页路由
    app.get("/", ::renderIndexPage)

    if (false) {
        /*
        似乎这个发送是没问题的。但是网页中接收sse的功能没有走通。
        而且 真的应用 还需要sessionid

         */
        // 2. 建立 SSE 连接管道
        app.sse("/sse") { client ->

            _println("step76437 新建 SSE 连接: ${client}")

            // 设置配置，维持连接
            client.keepAlive()

            sseClients.add(client)
// 显式指定 Header，防止某些中间件或 Javalin 内部误判
//        client.ctx().header("Content-Type", "text/event-stream")
//        client.ctx().header("Cache-Control", "no-cache")
//        client.ctx().header("Connection", "keep-alive")

            // 建立连接后立即发送一条 init 事件或注释，激活并保持 Stream 打开
            client.sendEvent("connected", "ok")

            client.onClose {
                _println("step40625 SSE 连接关闭 $client")
                sseClients.remove(client)
            }

        }

        setupSse(app)
    }


    // 3. 搜索提交接口
    app.post("/search") { ctx ->
        val queryText = ctx.formParam("query") ?: ""
        val queryId = System.currentTimeMillis().toString()

        _println("step52263 search $queryText")
        // 使用 Kotlin HTML DSL 生成查询结果片段
        val resultHtml = buildString {
            appendHTML().div {
                style = "padding: 10px; border: 1px solid #4CAF50; background-color: #e8f5e9; border-radius: 4px;"

                strong { +"查询结果 (ID: $queryId):" }
                p { +(queryText.ifBlank { "（提交内容为空）xxx " }) }
                small {
                    style = "color: #666;"
                    +"处理完成时间: ${LocalTime.now()}"
                }
            }
        }


        if (true) {
            // 直接在 POST 响应中返回 HTML 片段，无需经过 SSE
            ctx.contentType("text/html; charset=utf-8")
            ctx.result(resultHtml)
        }


        if (false) {

            queryStore[queryId] = resultHtml

            // 通过 SSE 发送 refresh 事件，附带当前 queryId 作为 event data
            sseClients.forEach { client ->
                client.sendEvent("refresh", queryId)
                _println("step75182 send-refresh $client $queryId")

            }

            // 提交后静默响应，返回 200 OK
            ctx.status(200)
        }
    }

    // 4. 数据获取接口：根据 queryId 返回对应的 HTML 片段
    app.get("/results") { ctx ->
        val queryId = ctx.queryParam("queryId")
        _println("step90126 $queryId")
        val result = queryStore[queryId] ?: buildString {
            appendHTML().p { +"暂无查询结果。" }
        }

        ctx.contentType("text/html; charset=utf-8")
        ctx.result(result)
    }

    _println("🚀 Javalin 已启动：http://localhost:7000")
}

/**
 * 使用 kotlinx.html 渲染 index 页面
 */
fun renderIndexPage(ctx: Context) {
    val htmlContent = buildString {
        appendHTML().html {
            lang = "zh-CN"
            head {
                meta { charset = "UTF-8" }
                title { +"Javalin + HTMX + SSE Demo" }

                // 引入 HTMX 及其 SSE 扩展
                script { src = "https://unpkg.com/htmx.org@2.0.10" }
                script { src = "https://unpkg.com/htmx.org@2.0.10/dist/ext/sse.js" }

                style {
                    unsafe {
                        +"""
                        body { font-family: sans-serif; max-width: 600px; margin: 40px auto; padding: 0 20px; }
                        textarea { width: 100%; height: 100px; box-sizing: border-box; margin-bottom: 10px; }
                        button { padding: 8px 16px; cursor: pointer; }
                        #result-box { margin-top: 20px; padding: 15px; border: 1px dashed #ccc; min-height: 80px; }
                        """.trimIndent()
                    }
                }
            }
            body {
                h2 { +"HTMX + SSE 异步搜索 Demo" }



                if (true) {
                    form {
                        attributes["hx-post"] = "/search"
                        // 直接将服务端返回的 HTML 替换到 #result-box 中
                        attributes["hx-target"] = "#result-box"
                        attributes["hx-swap"] = "innerHTML"

                        textArea { name = "query" }
                        button(type = ButtonType.submit) { +"搜索" }
                    }

                    div {
                        id = "result-box"
                        p { +"等待提交搜索..." }
                    }
                }


                if (false) {
                    // 搜索表单
                    form {
                        attributes["hx-post"] = "/search"
                        attributes["hx-swap"] = "none"
                        attributes["hx-on::after-request"] = "if(event.detail.successful) this.reset()"

                        textArea {
                            name = "query"
                            placeholder = "请输入搜索内容..."
                        }
                        br()
                        button(type = ButtonType.submit) { +"搜索" }
                    }

                    hr()

                    // 外层 div：配置 SSE 扩展并连接服务端
                    div {
                        attributes["hx-ext"] = "sse"
                        attributes["sse-connect"] = "/sse"

                        h3 { +"搜索结果：" }

                        // 展示 div：监听 sse:refresh 事件，并通过 hx-vals 将 event.detail.data 作为 queryId 传给 /results 接口
                        div {
                            id = "result-box"
                            attributes["hx-get"] = "/results"
                            attributes["hx-trigger"] = "sse:refresh"

                            // 2. 正确从 SSE 的 detail 中提取数据：HTMX SSE 扩展触发的事件，数据保存在 event.detail 结构中
                            attributes["hx-vals"] =
                                "js:{queryId: event.detail ? (event.detail.data || event.detail.value) : ''}"


                            p {
                                style = "color: #888;"
                                +"等待提交搜索..."
                            }
                        }
                    }
                }


            }
        }
    }

    ctx.contentType("text/html; charset=utf-8")
    ctx.result(htmlContent)
}