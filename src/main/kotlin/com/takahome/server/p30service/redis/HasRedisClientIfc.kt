package com.takahome.server.p30service.redis

import org.redisson.api.RedissonClient

interface HasRedisClientIfc {
    val redisClient: RedissonClient
}