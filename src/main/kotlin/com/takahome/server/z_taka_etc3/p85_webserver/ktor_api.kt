package com.takahome.server.z_taka_etc3.p85_webserver

import com.dkn.common.acommon.log_info
import com.dkn.dkmp.http.HelloObj
import com.dkn.dkmp.ytb.IPortsConfig
import com.dkn.dkmp.ytb.IServiceUIKmp
import com.dkn.dkmp.ytb.QueryRequest
import com.dkn.dkmp.ytb.QueryResult
import com.dkn.z_taka_etc1.p42etc.IFilesService
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import io.ktor.http.*
import io.ktor.serialization.gson.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.http.content.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.slf4j.event.Level

fun startKtorServer() {
    val port = IPortsConfig.curr.server_port_ktor
    embeddedServer(Netty, port = port) {
//        install(Logging) {
//            level = LogLevel.ALL
//        }

        install(CallLogging) {
            level = Level.TRACE
            format { call ->
                val status = call.response.status()
                "${call.request.httpMethod.value} ${call.request.uri} -> $status"
            }
        }

        // 确保在routing之前安装ContentNegotiation
        install(ContentNegotiation) {
            gson {
                setPrettyPrinting()
                serializeNulls()
            }
        }
        configureRouting()

    }.start(wait = false)

}

//@OptIn(ExperimentalAtomicApi::class)
fun Application.configureRouting() {
//    val hellocnt = AtomicLong(0)
    var hellocnt = 0L

    fun incrementAndFetch(): Long {
        hellocnt += 1
        return hellocnt
    }

    suspend fun f_build_hello(call: RoutingCall) {
        val msg = "Welcome 欢迎访问Ktor Web服务 ALLOK!"

        val hobj = HelloObj(
            id = incrementAndFetch(),
            s = msg, x = 11, y = 11.11
        )

        log_info("http hello start. id:${hobj.id}")
        call.respond(hobj)

        if (false) {
            call.respond(
                mapOf(
                    "app" to "Ktor Demo",
                    "version" to "1.0.0",
                    "abc" to 123,
                    "description" to "URL路由映射示例"
                )
            )
        }

        if (false) {
            call.respondText(msg, ContentType.Text.Plain)
        }
    }



    routing {
        // 1. 静态路由 - 精确匹配
        get("/") {
            call.respondText("欢迎访问Ktor Web服务!", ContentType.Text.Html)
        }


        // 4. 嵌套路由
        route("/api/v1") {

            route("/hello") {
                get { f_build_hello(call) }
                post { f_build_hello(call) }
            }

            // video相关API
            route("/videos") {

                get {
                    val category = call.request.queryParameters["category"] ?: "all"
                    val products = getProductsByCategory(category)
                    call.respond(products)
                }

                post("/query") {
                    val request = call.receive<QueryRequest>()

                    val qr: QueryResult = f_videos_query(
                        cfg = ConfigUnknownCIfc.curr,
                        fs = IFilesService.curr,
                        su = IServiceUIKmp.curr,
                        req = request,
                    )

                    call.respond(HttpStatusCode.OK, qr)
                }



                get("/{id}") {
                    val productId =
                        call.parameters["id"] ?: return@get call.respondText("缺少商品ID")
                    val product = getProductById(productId.toIntOrNull() ?: 0)
                    if (product != null) {
                        call.respond(product)
                    } else {
                        call.respond(HttpStatusCode.NotFound)
                    }
                }
            }

            //----------------------------------------------------


            // 用户相关API
            route("/users") {
                get {
                    call.respond(getAllUsers())
                }

                get("/{id}") {
                    val userId = call.parameters["id"] ?: return@get call.respondText("缺少用户ID")
                    val user = null//getUserById(userId.toIntOrNull() ?: 0)
                    if (user != null) {
                        call.respond(user)
                    } else {
                        call.respond(HttpStatusCode.NotFound)
                    }
                }

                post {
                    val user = call.receive<TmpUser>()
                    val createdUser = createUser(user)
                    call.respond(HttpStatusCode.Created, createdUser)
                }

                put("/{id}") {
                    val userId = call.parameters["id"] ?: return@put call.respondText("缺少用户ID")
                    val user = call.receive<TmpUser>()
                    val updatedUser = updateUser(userId.toInt(), user)
                    call.respond(updatedUser)
                }

                delete("/{id}") {
                    val userId =
                        call.parameters["id"] ?: return@delete call.respondText("缺少用户ID")
                    deleteUser(userId.toInt())
                    call.respond(HttpStatusCode.NoContent)
                }
            }

            // 商品相关API
            route("/products") {
                get {
                    val category = call.request.queryParameters["category"] ?: "all"
                    val products = getProductsByCategory(category)
                    call.respond(products)
                }

                get("/{id}") {
                    val productId =
                        call.parameters["id"] ?: return@get call.respondText("缺少商品ID")
                    val product = getProductById(productId.toIntOrNull() ?: 0)
                    if (product != null) {
                        call.respond(product)
                    } else {
                        call.respond(HttpStatusCode.NotFound)
                    }
                }
            }


        }


        // 5. 可选参数路由
        get("/blog/{year}/{month?}/{day?}") {
            val year = call.parameters["year"] ?: return@get call.respondText("缺少年份")
            val month = call.parameters["month"] ?: "01"
            val day = call.parameters["day"] ?: "01"

            call.respond(
                mapOf(
                    "date" to "$year-$month-$day",
                    "posts" to listOf(
                        mapOf("title" to "文章1", "content" to "内容1"),
                        mapOf("title" to "文章2", "content" to "内容2")
                    )
                )
            )
        }



        get("/about") {
            call.respond(
                mapOf(
                    "app" to "Ktor Demo",
                    "version" to "1.0.0",
                    "description" to "URL路由映射示例"
                )
            )
        }

        // 2. 路径参数路由
        get("/user/{id}") {
            val userId = call.parameters["id"] ?: return@get call.respondText("缺少用户ID")

            // 模拟从数据库获取用户
            val user = null//getUserById(userId.toIntOrNull() ?: 0)
            if (user != null) {
                call.respond(user)
            } else {
                call.respond(HttpStatusCode.NotFound, "用户不存在")
            }
        }

        get("/user/{id}/profile") {
            val userId = call.parameters["id"] ?: return@get call.respondText("缺少用户ID")
            call.respond(
                mapOf(
                    "userId" to userId,
                    "profile" to mapOf(
                        "bio" to "这是用户",
                        "joinedDate" to "2024-01-01"
                    )
                )
            )
        }

        // 3. 查询参数路由
        get("/search") {
            val keyword = call.request.queryParameters["q"] ?: ""
            val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
            val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 10

            val results = listOf<TmpProduct>()// searchProducts(keyword, page, size)
            call.respond(
                mapOf(
                    "keyword" to keyword,
                    "page" to page,
                    "size" to size,
                    "total" to results.size,
                    "results" to results
                )
            )
        }


        // 6. 通配符路由
        get("/files/{path...}") {
            val path = call.parameters.getAll("path")?.joinToString("/") ?: ""
            call.respond(
                mapOf(
                    "requestedPath" to path,
                    "type" to if (path.endsWith(".txt")) "文本文件" else "其他文件"
                )
            )
        }

        // 7. 静态资源路由
        static("/static") {
            resources("static")
        }

        // 8. 404处理
        get("/{...}") {
            call.respond(HttpStatusCode.NotFound, "页面不存在")
        }
    }
}






