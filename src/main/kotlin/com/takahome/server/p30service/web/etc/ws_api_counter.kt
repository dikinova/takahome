package com.takahome.server.p30service.web.etc

import com.dkn.jvm.dcommon.AT3
import com.takahome.p235parser.web.demo.demo1.htmlDsl
import com.takahome.server.p30service.web.VideoServer.takahome_ws_url_prefix
import com.takahome.server.p30service.web.getAndPost
import io.javalin.Javalin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.html.body
import kotlinx.html.div
import kotlinx.html.id
import kotlinx.html.style
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.seconds


@OptIn(ExperimentalAtomicApi::class)
fun route_api_counter(app: Javalin) {
    val counter = AtomicLong(0)
    AT3.corIoScope.launch {
        while (true) {
            delay(1.seconds)
            counter.fetchAndAdd(1)
        }
    }
    // 2. HTMX 局部刷新接口：仅返回计数器组件片段
    app.getAndPost("/api/counter") { ctx ->
        val currentCount = counter.load()

        // 仅返回 counter-container 这个 div 片段
        ctx.htmlDsl {
            // 注意：返回的根元素需要包含相同的 id 和 hx-* 属性，以保证下一次轮询能接着执行
            body {
                div {
                    id = "counter-container"
                    attributes["hx-get"] = "$takahome_ws_url_prefix/api/counter"
                    attributes["hx-trigger"] = "every 1s"
                    attributes["hx-swap"] = "outerHTML"
                    style = "font-size: 24px; font-weight: bold; color: #2b6cb0;"

                    +"当前计数2: $currentCount"
                }
            }

        }
    }
}