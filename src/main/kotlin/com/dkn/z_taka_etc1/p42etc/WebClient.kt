package com.dkn.z_taka_etc1.p42etc

import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.log2_info
import com.dkn.z_taka_etc1.p42etc.WebServer.server_port
import com.takahome.server.p30service.etc.work_cache_dir
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.TimeUnit


fun main() {

    val fileUrl = WebClient.demo_localhost_fileurl

    WebClient.f_fetch_simple_files(fileUrl)

}


object WebClient {
    val demo_localhost_fileurl by lazy { "http://localhost:8080/simple_files" }

    val demo_35_fileurl by lazy { "http://192.168.0.35:${server_port}${WebServer.url_all_files}" }


    fun f_fetch_simple_files(fileUrl: String): File {

        log2_info("step69270 fetch url start. $fileUrl")
        // ================================
        // 1️⃣ 创建 OkHttpClient（带代理 + 超时配置）
        // ================================
        val proxy = Proxy(
            Proxy.Type.HTTP,
            InetSocketAddress("127.0.0.1", 7890)
        ) // 可选
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
//        .proxy(proxy) // 如果不需要代理，可以删掉这行
            .build()


        // ================================
        // 3️⃣ 下载文件并保存到本地
        // ================================
        val getFile = Request.Builder().url(fileUrl).build()

        client.newCall(getFile).execute().use { response ->
            if (!response.isSuccessful) throw IOException("下载失败: " + response)
//        val bytes: ByteArray = response.body!!.bytes()

            val f = File(work_cache_dir(), "simple_files.data")
            f.deleteIgnoreError()
            f.outputStream().use { fos ->
                response.body!!.byteStream().copyTo(fos)
            }

            log2_info("step94748 download and write file $f")

            return f
//        println("✅ 文件已保存到 download.png")
        }
    }
}

