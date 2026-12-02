package com.dkn.z_taka_etc1.p80ui_kmp

import com.dkn.dkmp.etc.ErrorResponse
import com.dkn.dkmp.http.HelloObj
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json


// 创建 HttpClient 实例
val client = HttpClient(CIO) {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }

    // 可选：配置默认请求参数
    expectSuccess = false // 不自动抛出异常，让我们自己处理错误状态
}


@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
)

@Serializable
data class LoginResponse(
    val token: String,
    val userId: Int,
    val username: String,
    val expiresIn: Long,
)

suspend fun login(username: String, password: String): LoginResponse? {
    val request = LoginRequest(username, password)

    return try {
        val response: HttpResponse = client.post("https://api.example.com/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }

        when (response.status) {
            HttpStatusCode.OK -> {
                // 成功时解析响应
                response.body<LoginResponse>()
            }

            else -> {
                // 处理错误响应
                val error = response.body<ErrorResponse>()
                println("登录失败: ${error.error}")
                null
            }
        }
    } catch (e: Exception) {
        println("网络请求异常: ${e.message}")
        null
    }
}

suspend fun hello(): HelloObj? {
//    val request = LoginRequest(username, password)

    return try {
        val response: HttpResponse = client.post("http://localhost:8080/hello") {
            contentType(ContentType.Application.Json)
            setBody(_root_ide_package_.com.dkn.dkmp.http.HelloObj.dummy_a)
        }

        when (response.status) {
            HttpStatusCode.OK -> {
                // 成功时解析响应
                response.body<HelloObj>()
            }

            else -> {
                // 处理错误响应
                val error = response.body<ErrorResponse>()
                println("登录失败: ${error.error}")
                null
            }
        }
    } catch (e: Exception) {
        println("网络请求异常: ${e.message}")
        null
    }
}

