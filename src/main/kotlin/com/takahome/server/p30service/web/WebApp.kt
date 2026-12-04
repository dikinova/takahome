@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p30service.web

//import com.takahome.p35parser.web.register_routes
import com.dkn.common.acommon.ytb.appCommon
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.ccommon.learn_java.User
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.jcommon.web.setupDirectoryListing
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import io.javalin.Javalin
import io.javalin.config.JavalinConfig
import io.javalin.http.Context
import io.javalin.http.Handler
import io.javalin.http.staticfiles.Location
import io.javalin.http.staticfiles.StaticFileConfig
import io.javalin.plugin.bundled.CorsPluginConfig
import io.javalin.plugin.bundled.CorsPluginConfig.CorsRule
import java.nio.file.Paths
import java.util.function.Consumer
import kotlin.concurrent.atomics.ExperimentalAtomicApi

object WebApp {
    @JvmStatic
    fun main(args: Array<String>) {
        val app = Javalin.create()
            .get("/", Handler { ctx: Context? -> ctx!!.result("Hello World") })
            .get("/api/users/{id}", Handler { ctx: Context? ->
                val userId = ctx!!.pathParam("id")
                ctx.json(User(userId, 122))
            })
            .start(8080)
    }

    private fun __startOLD() {
        val app = Javalin.create()
            .get("/", Handler { ctx: Context? -> ctx!!.result("Hello World") })
            .get("/api/users/{id}", Handler { ctx: Context? ->
                val userId = ctx!!.pathParam("id")
                ctx.json(User(userId, 122))
            })
            .start(8080)
    }

    fun start() {
        val app = Javalin.create(Consumer { config: JavalinConfig ->

            // 明确指定监听在 0.0.0.0（所有网卡）
            config.jetty.defaultHost = "0.0.0.0"

            //            var app_para=AppContext._current.g;
            config.staticFiles.add(Consumer { staticFiles: StaticFileConfig ->

                if (true) {
                    /*
                    url /takahome/public/files
                    filesystem /takahome/work/file

                     */
                    staticFiles.hostedPath = appCommon.routes.url_takahome_files() // URL 访问前缀
                    staticFiles.location = Location.EXTERNAL // 指定类型为 file system
                    staticFiles.directory = appDirLayout.work_file_dir.absolutePath
                }

                //                var VER="classpath";
                var VER = if (appPara.dev_para_static_path != null) "fs" else "classpath"

                when (VER) {
                    "classpath" -> {
                        /*
                        url /takahome/public/static
                        classpath src/main/resource /static

                         */
                        staticFiles.hostedPath = appCommon.routes.url_takahome_static() // URL 访问前缀
                        staticFiles.location = Location.CLASSPATH // 指定类型为 Classpath
                        staticFiles.directory = "/static" // src/com.takahome.installer.main/resources 内部的路径
                    }

                    "fs" -> {
                        /*
                                                这是方便调试客户端代码 js代码
                            /media/f/UDIKIB/takahome/src/com.takahome.installer.main/kotlin/com/takahome/p35parser/web/JWebApp.java
                             */

                        ATAssert(appPara.dev_para_static_path!!.toFile().exists()) { "err57255" }
                        staticFiles.hostedPath = appCommon.routes.url_takahome_static() // URL 访问前缀
                        staticFiles.directory = appPara.dev_para_static_path!!
                        //                        "/media/f/UDIKIB/takahome/src/com.takahome.installer.main/resources/static" // src/com.takahome.installer.main/resources 内部的路径
                        staticFiles.location = Location.EXTERNAL // 指定类型为 file system
                    }

                    else -> {
                        AT3.never()
                    }
                }
            })

            // 如果需要开启 CORS 跨域（可选）
            config.bundledPlugins.enableCors(Consumer { cors: CorsPluginConfig ->
                cors.addRule(Consumer { it: CorsRule? -> it!!.anyHost() })
            })
        })


        //todo 这个配置没有成功 不知是什么问题？
        setupDirectoryListing(
            app = app,
            urlPrefix = "/takahome/file",
            root = Paths.get("/takahome/file")
        )

        // 给所有的静态资源响应添加/补全 UTF-8 编码头
        app.before("/takahome/public/static/*", Handler { ctx: Context ->
            val path = ctx.path()
            if (path.endsWith(".txt")) {
                /*
                这个似乎没有生效？不知道什么原因
                 */
                ctx.contentType("text/plain; charset=UTF-8")
            }
        })

        app.before { ctx ->
            /*
            不希望 /report 干扰计数

             */
            val path = ctx.path()
            val report = path.endsWith("/report")
            if (!report) {
                appCtx.state.web_hit_before.addAndFetch(1)
            }
            if (false) {
                println("REQUEST ${ctx.method()} ${ctx.path()}")
            }
        }

        app.after { ctx ->
            val path = ctx.path()
            val report = path.endsWith("/report")
            if (!report) {
                appCtx.state.web_hit_after.addAndFetch(1)
            }
            if (false) {
                println("RESPONSE ${ctx.status()} ${ctx.path()}")
            }
        }

        app.exception(Exception::class.java) { e, ctx ->
            /*
            GET http://localhost:7070/takahome/user/list?page=2&size=10
            ctx.path()
            /takahome/user/list

             */
            val path = ctx.path()
            appCtx.state.web_hit_except.addAndFetch(1)
            AT2.recordCnt(
                TakaServerLogEvent.v1075_WebErr,
                t = true,
                msg = "path:$path error: ${e.message?.take(300)}"
            )
            val msg = "err96371 ${ctx.method()} ${ctx.path()}: ${e.message}"
            appLogger.info(msg, e)
            if (false) {
                println(msg)
            }
        }

        VideoServer.register_routes(app)

        // 启动服务器并监听指定端口（例如 8080）
        app.start(VideoServer.server_port)
    }


} /*


java开发中使用jJavalin作为web server。现在需要提供下载mp4文件的接口，Javalin内部是否有高性能的文件下载的功能呢
 */


