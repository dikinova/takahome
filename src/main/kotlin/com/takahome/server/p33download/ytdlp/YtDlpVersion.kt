@file:Suppress("ConvertToStringTemplate")

package com.takahome.server.p33download.ytdlp

import com.dkn.common.acommon.log_warn
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p33download.config.AppProxyConfig
import java.net.InetSocketAddress
import java.net.ProxySelector
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.regex.Pattern


object YtDlpVersion {
//    private val CLIENT: HttpClient get() = _client()

    private var _pinfo: AppProxyConfig? = null

    private fun _client(_pinfo: AppProxyConfig?): HttpClient {
        val client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .let {
                setProxyConfig(it, _pinfo)
            }
            .build()

        return client
    }

    private fun setProxyConfig(builder: HttpClient.Builder, _pinfo: AppProxyConfig?): HttpClient.Builder {
        return when {
            _pinfo?.urlReplaceEnv() == null -> builder
            else -> {
                /*
                            它使用的是 HTTP Proxy，不是 SOCKS Proxy。
                            原因是 ProxySelector.of() 內部創建的是 HTTP 類型的 Proxy。
                             */
                builder.proxy(
                    proxySelectorOf(
                        _pinfo.urlReplaceEnv()!!
                    )
                    //                            ProxySelector.of(
                    //                                InetSocketAddress(_pinfo!!.url, _pinfo!!.port)
                    //                            )
                )
            }
        }
    }

    private val TAG_PATTERN: Pattern =
        Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"")

    @Throws(Exception::class)
    private fun latestVersionFromGithub(): String? {
        val request = HttpRequest.newBuilder()
            .uri(
                URI.create(
                    "https://api.github.com/repos/yt-dlp/yt-dlp/releases/latest"
                )
            )
            .timeout(Duration.ofSeconds(10))
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "Java-yt-dlp-version-checker")
            .GET()
            .build()

        val response = _client(_pinfo).send<String?>(
            request,
            HttpResponse.BodyHandlers.ofString()
        )

        if (response.statusCode() != 200) {
            log_warn(
                "err39773 GitHub API request failure, HTTP status: ${response.statusCode()}"
            )
            return null
        }

        val rbody = response.body()
        val matcher = TAG_PATTERN.matcher(rbody)

        ATAssert(matcher.find()) {
            "err39773 GitHub API bad tag_name. ${rbody.take(1000 * 1)}"
        }

        return matcher.group(1)
    }


    fun ytdlpLatestVersionFromGithub(proxyInfo: AppProxyConfig?): Result<String> {
        _pinfo = proxyInfo

        val v = runCatching {
            latestVersionFromGithub()
        }

        return when {
            v.isSuccess && v.getOrNull() != null -> {
                Result.success(v.getOrNull()!!)
            }

            else -> Result.failure(IllegalStateException("err39773"))
        }

//        return if (v.getOrNull() == null)  else v.

    }


    fun proxySelectorOf(url: String): ProxySelector {
        val uri = URI(url)

        val host = uri.host
            ?: throw IllegalArgumentException("err86407 Invalid proxy URL: $url")

        val port = uri.port
            .takeIf { it >= 0 }
            ?: when (uri.scheme) {
                "http" -> 80
                "https" -> 443
                "socks", "socks5" -> 1080
                else -> throw IllegalArgumentException("Unknown proxy port: $url")
            }

        return ProxySelector.of(
            InetSocketAddress(host, port)
        )
    }


}

@Throws(Exception::class)
fun main(args: Array<String>) {
    val latest: String? =
        YtDlpVersion.ytdlpLatestVersionFromGithub(AppProxyConfig(url = "http://192.168.8.80:7894")).getOrNull()
    println("yt-dlp 最新版本: [$latest]")
}

