package com.dkn.jvm.bcommon

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.time.Duration

class GetExampleOkHttpClient {
    val client: OkHttpClient = OkHttpClient()
        .newBuilder()
        .callTimeout(Duration.ofSeconds(3))
        .build()

    @Throws(IOException::class)
    fun geturl(url: String): String {
        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).execute().use { response ->
            return response.body!!.string()
        }
    }


    companion object {
        @Throws(IOException::class)
        @JvmStatic
        fun main(args: Array<String>) {
            val example = GetExampleOkHttpClient()
            val response = example.geturl("https://raw.github.com/square/okhttp/master/README.md")
            println(response)
        }
    }
}