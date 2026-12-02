package com.takahome.server.p33download.redis

import org.redisson.api.RedissonClient

interface HasRedisClientIfc {
    val redisClient: RedissonClient
}