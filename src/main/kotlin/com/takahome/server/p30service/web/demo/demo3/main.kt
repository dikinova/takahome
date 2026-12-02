package com.takahome.server.p30service.web.demo.demo3

import io.javalin.Javalin
import io.javalin.config.JavalinConfig
import io.javalin.http.staticfiles.Location

fun main() {
    val app = Javalin.create { config ->
        f_static_resource(config)
    }.start(7070)
}

private fun f_static_resource(config: JavalinConfig) {
    config.staticFiles.add { staticFiles ->
        staticFiles.hostedPath = "/static"
        staticFiles.directory = "/static"
        staticFiles.location = Location.CLASSPATH
    }
}