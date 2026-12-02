@file:Suppress("UsePropertyAccessSyntax")

package com.takahome.server.p33download.service

import com.dkn.jvm.bcommon.toMd5HexStringLower
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.redis.HasRedisClientIfc
import com.takahome.server.p33download.redis.withRedisLock
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking

class YtdlpService {

    val _key_ytdlp_executor by lazy {
        KeyedSerializerExecutor()
    }

    @Suppress("SimplifyBooleanWithConstants")
    fun <T> ytdlpRunWithRedisLock(
        rdsClient: HasRedisClientIfc,
//        hostKey: String,
        info: String? = null,
        task: suspend () -> T
    ): T {
        val hostKey = appCtx.redisHostKey

        when {
            true || appPara.redis != null -> {
                return withRedisLock(rdsClient.redisClient, toLockName(hostKey)) {
                    runBlocking {
                        runJob(hostKey, task)
                    }
                }
            }

            else -> {
                AT3.unsupported()
                return runBlocking {
                    runJob(hostKey, task)
                }
            }
        }

    }

    private suspend fun <T> runJob(host: String, task: suspend () -> T): T {
        val job: Deferred<T> = AT3.corIoScope.async {
            try {
                _key_ytdlp_executor.execute(host, block = task)
            } finally {
            }
        }
        return job.await()
    }

    companion object {
        val curr by lazy { YtdlpService() }
    }
}


/*
        //这个key的计算方式不能随便更改。否则就无法正常运行。
//        val KEY =  "ytb-$host"
        这是多个节点之间共享的
 */
fun toLockName(hostname: String): String {
    val hex = hostname.toMd5HexStringLower().take(6)
    val key = "LOCK-$hex"
    return key
}


