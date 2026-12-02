package com.dkn.jvm.bcommon

import com.dkn.dkmp.etc.WebsiteUrlItem
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

val http_client_example = GetExampleOkHttpClient()

fun geturl_c(url: String?): String? {
    if (url == null) {
        return null
    }

    try {
        val r: String = http_client_example.geturl(url)
        return r
    } catch (e: Exception) {
        log2_debug(e)
        return null
    }
}

fun geturl(url: String): Pair<String, String?> {

    return Pair(url, geturl_c(url))
//    if (url == null) {
//        return null
//    }
//
//    try {
//        val r: String = http_client_example.geturl(url)
//        return r
//    } catch (e: Exception) {
//        log_debug(e)
//        return null
//    }
}

class NetworkUtil {
    companion object {

        suspend fun check_url_items(items: List<WebsiteUrlItem>): Map<String, String?> {
            val res = mutableMapOf<String, String?>()
            coroutineScope {
                items.forEach { its ->
                    launch {
                        val r = geturl_c(its.urlstr)
                        if (r != null) {
                            res.put(its.urlstr, r)
                        }
                    }
                }
            }
            return res.toMap()
        }

    }
}