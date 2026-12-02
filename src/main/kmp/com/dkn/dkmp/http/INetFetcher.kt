package com.dkn.dkmp.http

import com.dkn.dkmp.ytb.QueryRequest
import com.dkn.dkmp.ytb.QueryResult

interface INetFetcher {
    suspend fun api_hello(): NetworkResponse<HelloObj>
    suspend fun api_query(req: QueryRequest): NetworkResponse<QueryResult>

    companion object {
        lateinit var curr: INetFetcher
    }
}