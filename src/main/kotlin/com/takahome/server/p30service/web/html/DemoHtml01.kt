
import kotlinx.html.*
import kotlinx.html.stream.appendHTML

// 1. 定义一个通用的 Card 组件
fun FlowContent.cardComponent(title: String, bodyText: String, badge: String? = null) {
    div(classes = "card shadow-md p-4 rounded-lg border") {
        div(classes = "flex justify-between items-center") {
            h3(classes = "text-xl font-bold") { +title }
            badge?.let {
                span(classes = "badge bg-blue-500 text-white px-2 py-1 rounded") { +it }
            }
        }
        p(classes = "mt-2 text-gray-600") { +bodyText }
    }
}

// 2. 组装页面并生成 HTML 文本
fun main() {
    val htmlContent = buildString {
        appendHTML().html {
            head {
                title("静态页面导出")
                link(rel = "stylesheet", href = "https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css")
            }
            body(classes = "bg-gray-100 p-8 space-y-4") {
                h1 { +"我的仪表盘" }

                // 像原生 Tag 一样复用组件
                cardComponent("系统状态", "所有服务运行正常", badge = "Online")
                cardComponent("存储使用率", "ZFS Pool 已用 45%")
            }
        }
    }

    // 输出到控制台或写入 static_build/index.html 即可
    println(htmlContent)
}



val css_提交时按钮旋转效果 by lazy{

    """
        
/* 1. 基础按钮样式与定位 */
.btn-loading {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 8px 16px;
  cursor: pointer;
}

/* 2. 默认隐藏 Spinner */
.btn-spinner {
  display: none;
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

/* 3. CSS 旋转动画 */
@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 4. HTMX 请求进行中时的状态（核心） */
/* 禁用按钮防止重复点击 */
.btn-loading.htmx-request {
  pointer-events: none;
  opacity: 0.8;
}

/* 隐藏原本的文字 */
.btn-loading.htmx-request .btn-text {
  display: none;
}

/* 显示旋转图标 */
.btn-loading.htmx-request .btn-spinner {
  display: inline-block;
}        
        
        
    """.trimIndent()
}