package com.takahome.server.p33download.redis.test1

import com.dkn.jvm.bcommon.thread_sleep
import com.github.houbb.heaven.util.util.RandomUtil
import org.redisson.Redisson
import org.redisson.api.RLock
import org.redisson.config.Config
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes


fun main() {
    faaa()
}

fun faaa() {


    val N = 10
    (0..N).forEach { tid ->

        thread(start = true, isDaemon = true) {

            // 1. 创建配置对象
            val config = Config()

            // 2. 配置单节点连接
            // 如果 Redis 设置了密码，需要调用 .setPassword("你的密码")
            // 如果使用 SSL 连接，协议改为 "rediss://"
            config.useSingleServer()
                .setAddress("redis://192.168.8.3:6379")
                .setPassword("helloworld") // 无密码则省略此行

            // 3. 创建 Redisson 客户端实例
            val redisson = Redisson.create(config)

            val lock: RLock = redisson.getLock("myLock")

            var cnt = 0

            while (true) {
                try {
                    // 尝试获取锁，最多等待 5 秒，不设置 leaseTimeout
                    if (lock.tryLock(60 * 5, TimeUnit.MINUTES)) {
                        // 执行业务，无论耗时多久，看门狗都会自动续期
//                    doBusiness()
                        cnt += 1
                        println("get lock $tid $cnt")
                    }
                } finally {
                    assert(lock.isHeldByCurrentThread)
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock()
                    }
                }

                thread_sleep(RandomUtil.random(100).milliseconds)

            }


        }
    }

    thread_sleep(3.minutes)


    // traditional lock method
//    lock.lock()


}


/*

创建多个client

创建N=10个线程

每个线程都通过redisson获取某个资源
    随机sleep 0-100ms


 */