package com.takahome.server.p35parser

import com.dkn.jvm.dcommon.AT3
import com.takahome.server.p30service.web.VideoServer
import java.io.File

fun f_gen_readme_default(lkdir: File, jobstartstr: String) {
//    val prefix = VideoServer.takahome_ws_url_prefix
    val pre = VideoServer.takahome_ws_url_prefix
    val ctt = """
                
                
local web server

time: ${AT3.dt_datetime_str_logger()}

[takahome-report]($pre/api/report)

[takahome-search]($pre/search)

[takahome-hello]($pre/hello)

[some video]($pre/api/ytb/video/GVcJf8ZSNe0.mp4)


[alist](/alist)

[nginx](/nginx)


```
query自动搜索的目录
${WebService2.query_dir_demo}
扩展名为.query.hocon
搜索结果存储的目录为 ${app_index_video_path}/tmp/query之下

job start: $jobstartstr
job end: ${AT3.dt_datetime_str_logger()}    

```

                
            
                
            """.trimIndent()
    File(lkdir, "readme.md").writeText(ctt)
}