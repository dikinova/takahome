package com.takahome.server.p30service.web.demo.demo3;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public class App {
    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
            config.staticFiles.add(staticFiles -> {
                staticFiles.hostedPath = "/static";     // URL 访问前缀
                staticFiles.directory = "/static";      // src/com.takahome.installer.main/resources 内部的路径
                staticFiles.location = Location.CLASSPATH; // 指定类型为 Classpath
            });
        }).start(7070);
    }
}


/*




 */