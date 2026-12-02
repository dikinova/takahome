package com.takahome.server.p33download.redis

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.trimToNull
import com.takahome.server.p33download.config.AppConfigJson.Companion.getEnvPassword
import com.takahome.server.p33download.config.AppConfigJson.Companion.replaceEnv
//import com.takahome.server.jcommon.etc.replaceEnv
import kotlinx.serialization.Serializable
import org.redisson.Redisson
import org.redisson.api.RedissonClient
import org.redisson.config.Config

@Serializable
class AppRedisConfig(
    val url: String,
    val password: String? = null,
) {
    companion object {

        val _dummy by lazy {
            AppRedisConfig(url = "", password = "")
        }


        fun buildRedissonClient(cfg: AppRedisConfig): RedissonClient {

            // 1. 创建配置对象
            val config = Config()

            run {
                /*
                发现日志中 出现 LockTimeout
                方法 A：适当增加 Watchdog timeout 单位是毫秒。
                如果你的任务可能执行很长时间，或者 JVM 偶尔出现较长的 GC pause，可以把 Watchdog timeout 从默认 30 秒增加到 120 秒
                这个参数不是任务的最大执行时间，而是 Watchdog 续期失败后，锁允许存活的时间窗口。
                 */
                config.setLockWatchdogTimeout(120_000);
            }


            // 2. 配置单节点连接
            // 如果 Redis 设置了密码，需要调用 .setPassword("你的密码")
            // 如果使用 SSL 连接，协议改为 "rediss://"
            val address = cfg.url.replaceEnv()
            val pwd = cfg.password?.trimToNull() ?: getEnvPassword()
            config.useSingleServer()
                .setAddress(address)
                .setPassword(pwd)

            // 3. 创建 Redisson 客户端实例
            val redisson = Redisson.create(config).NN("err89818 redis client error.")

            return redisson

//    val lock: RLock = redisson.getLock("myLock")


        }

    }
}