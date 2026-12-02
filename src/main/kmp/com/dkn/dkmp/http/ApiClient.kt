package com.dkn.dkmp.http

import com.dkn.dkmp.ytb.QueryRequest
import com.dkn.dkmp.ytb.QueryResult
import com.dkn.dkmp.etc.ErrorResponse
import io.ktor.client.*
import io.ktor.client.call.*
//import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*


class ApiClient(
//    private val baseUrl: String,
    val client: () -> HttpClient,
    val auto_new_client: Boolean = false,
) : INetFetcher {

    val single_client by lazy { client() }

    val _client: HttpClient
        get() {
            return if (auto_new_client) client() else single_client
        }

    override suspend fun api_hello(): NetworkResponse<HelloObj> {
        return _api_post(
//            baseUrl,
            "/api/v1/hello",
            HelloObj.dummy_a,
            _client
        )
    }

    override suspend fun api_query(req: QueryRequest): NetworkResponse<QueryResult> {
        return _api_post(
//            baseUrl,
            "/api/v1/videos/query", req, _client)
    }

//    suspend fun old_updateUser(id: Int, user: UserRequest): NetworkResponse<UserResponse> {
//        return post("/api/users/$id", user, client)
//    }

    fun close() {
        _client.close()
//        client.close()
    }
}


// 通用 POST 方法
suspend inline fun <reified T, reified R> _api_post(
//    baseurl: String,
    path: String,
    body: T,
    client: HttpClient,
): NetworkResponse<R> {
//    val path = "$baseurl$path"
    return try {
        val response: HttpResponse = client.post(path) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }

        if(true){

        }

        when (response.status) {


            HttpStatusCode.OK, HttpStatusCode.Created -> {
                NetworkResponse.success(response.body<R>())
            }

            else -> {
                val error = response.body<ErrorResponse>()
                NetworkResponse.error((error.error))
            }
        }
    } catch (e: Exception) {
        NetworkResponse.error(e.toString())
    }
}