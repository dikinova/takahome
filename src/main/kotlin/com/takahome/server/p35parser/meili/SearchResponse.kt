package com.takahome.server.p35parser.meili

import kotlinx.serialization.Serializable

@Serializable
class SearchResponse<T>(
    val hits: List<T>,
    val query: String,
    val offset: Int,
    val limit: Int,
    val estimatedTotalHits: Int,
) {
    /*
{
"hits": [
    {
        "id": "ce367255-7a8a-4b5a-9e81-a315faa50897",
        "title": "hello world 4",
        ...
        "tags": [
            "L4; L5; abc; L-downloading",
            "L4",
            "todo",
            "L-downloading"
        ],
        "star": 4,
        "_matchesPosition": {}
    }
],
"query": "",
"processingTimeMs": 0,
"limit": 20,
"offset": 0,
"estimatedTotalHits": 1,
"requestUid": "019d7756-f6de-79d3-8ec1-c2259b95dbb8"
}

     */


    companion object {

    }
}