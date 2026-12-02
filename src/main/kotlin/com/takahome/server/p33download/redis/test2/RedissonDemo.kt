package com.takahome.server.p33download.redis.test2

import org.redisson.Redisson
import org.redisson.config.Config

object RedissonDemo {
    @JvmStatic
    fun faaaa(args: Array<String>) {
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

        // 4. 在这里执行你的业务逻辑...
        // 例如操作分布式锁、集合等
        println("连接成功！")

        // 5. 应用关闭时销毁客户端
        // redisson.shutdown();
    }
}