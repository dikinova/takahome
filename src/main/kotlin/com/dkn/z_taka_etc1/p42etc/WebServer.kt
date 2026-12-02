package com.dkn.z_taka_etc1.p42etc

import com.alibaba.fastjson2.JSON
import com.dkn.dkmp.ytb.IPortsConfig
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.toJavaArrayList
import com.dkn.jvm.ccommon.learn_java.KryoFileItemListExample
import com.dkn.jvm.dcommon.AT3
import com.fasterxml.jackson.databind.ObjectMapper
import com.takahome.server.p33download.appCtx
import io.javalin.Javalin
import io.javalin.http.Context
import io.javalin.http.Handler
import org.msgpack.jackson.dataformat.MessagePackFactory
import java.util.Map


object WebServer {
    @JvmStatic
    fun main(args: Array<String>) {

//        start_webserver_Javalin()

        if (false) {

            val app = Javalin.create().start(8080)
            app.get("/hello", Handler { ctx: Context -> ctx.result("Hello Javalin!") })
            app.post("/echo", Handler { ctx: Context -> ctx.json(Map.of<String?, String?>("you_said", ctx.body())) })
        }
    }

    val server_port get() = IPortsConfig.curr.server_port_javalin

    val url_all_files = "/simple_files"
    val url_dest_files = "/dest_files"

    fun start_webserver_Javalin() {
        val app = Javalin.create().start(server_port)

        app.get("/hello", Handler { ctx: Context ->
            ctx.result("Hello Javalin! 大家好 ${AT3.fepochMS()}")
        })

        app.post("/echo", Handler { ctx: Context ->
            ctx.json(Map.of<String, String>("you_said", ctx.body()))
        })

        app.get(url_all_files, Handler { ctx: Context ->
            val all_sfis: List<SimpleFileItemJava> = appCtx.repo_service3.all_sfis
            f_write_response(ctx, all_sfis)
        })

        app.get(url_dest_files, Handler { ctx: Context ->
            val all_sfis: List<SimpleFileItemJava> = appCtx.repo_service3.dest_sfis
            f_write_response(ctx, all_sfis)
        })

        log2_info("step18319 web server started. port:$server_port")

    }
}

private fun f_write_response(ctx: Context, all_sfis: List<SimpleFileItemJava>) {
    ctx.contentType("application/octet-stream")
    ctx.header("Content-Disposition", "attachment; filename=data.bin")
    ctx.res().getOutputStream().use { os ->
        if (true) {
            KryoFileItemListExample.tofile(all_sfis.toJavaArrayList(), os)
        }
        if (false) {
            val msgpackMapper = ObjectMapper(MessagePackFactory())
            val ass = all_sfis.toJavaArrayList()
            msgpackMapper.writeValue(os, ass)
        }
        if (false)
            all_sfis.forEach { sfi ->
                os.write((JSON.toJSONString(sfi) + "\n").toByteArray())
            }
        os.flush() // 实时发送数据
    }
}
