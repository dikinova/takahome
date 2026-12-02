package com.dkn.dkmp.ytb

import com.dkn.dkmp.http.ApiClient
import com.dkn.dkmp.http.INetFetcher
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json


fun fbuild_client(baseUrl: String): HttpClient {
//    val cio: CIO = CIO
    val client: HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            })
        }

        // 添加默认请求头
        defaultRequest {
            url(baseUrl)
            header("Content-Type", "application/json")
            header("Accept", "application/json")
        }
    }
    return client
}

fun INetFetcher.Companion.simple_fetcher(baseUrl: String, auto_new_client: Boolean=false): INetFetcher {

    val api = ApiClient({ fbuild_client(baseUrl) }, auto_new_client = auto_new_client)
    return api
}