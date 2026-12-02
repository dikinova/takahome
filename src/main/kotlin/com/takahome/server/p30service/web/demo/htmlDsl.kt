package com.takahome.p235parser.web.demo.demo1

import io.javalin.Javalin
import io.javalin.http.Context
import kotlinx.html.*
import kotlinx.html.stream.appendHTML
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

// 辅助扩展函数：渲染 kotlinx.html DSL
fun Context.htmlDsl(block: HTML.() -> Unit) {
    val htmlContent = buildString {
        appendHTML().html(block = block)
    }
    this.contentType("text/html; charset=utf-8").result(htmlContent)
}

fun main() {
    // 模拟后端的周期更新计数器（例如后台线程每秒加 1）
    val counter = AtomicInteger(0)
    val scheduler = Executors.newSingleThreadScheduledExecutor()
    scheduler.scheduleAtFixedRate({
        counter.incrementAndGet()
    }, 0, 1, TimeUnit.SECONDS)

    val app = Javalin.create().start(7000)

    val prefix="http://192.168.0.142:8080"

    // 1. 首页路由：渲染完整页面
    app.get("/") { ctx ->

        ctx.htmlDsl {
            head {
                title("HTMX 周期计数器")
                // 引入 HTMX 库
                script { src = "https://unpkg.com/htmx.org@1.9.10" }
            }
            body {
                h1 { +"后端周期计数器演示" }

                // 挂载计数器组件
                div {
                    id = "counter-container"
                    attributes["hx-get"] = "$prefix/api/counter"
                    attributes["hx-trigger"] = "load, every 1s"
                    attributes["hx-swap"] = "outerHTML"
                    +"加载中..."
                }
            }
        }
    }

    // 2. HTMX 局部刷新接口：仅返回计数器组件片段
    app.get("/api/counter2") { ctx ->
        val currentCount = counter.get()

        // 仅返回 counter-container 这个 div 片段
        ctx.htmlDsl {
            // 注意：返回的根元素需要包含相同的 id 和 hx-* 属性，以保证下一次轮询能接着执行
            body {
                div {
                    id = "counter-container"
                    attributes["hx-get"] = "$prefix/api/counter"
                    attributes["hx-trigger"] = "every 1s"
                    attributes["hx-swap"] = "outerHTML"
                    style = "font-size: 24px; font-weight: bold; color: #2b6cb0;"

                    +"当前计数: $currentCount"
                }
            }

        }
    }
}