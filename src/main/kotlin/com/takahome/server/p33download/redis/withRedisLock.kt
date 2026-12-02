package com.takahome.server.p33download.redis

import com.dkn.common.acommon.trimToNull
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.jcommon.TakaServerLogEvent
import org.redisson.api.RedissonClient

@Suppress("UsePropertyAccessSyntax")
fun <T> withRedisLock(
    rdsClient: RedissonClient,
    key: String,
    recordCnt: Boolean = true,
    job: () -> T
): T {
    /*
    这个函数 如果使用同一个key 可以嵌套调用吗？
    简单说 这个lock是可以重入的吗？
        是的，放心地嵌套使用吧。 只要 key 相同，Redisson 会识别出是同一个线程在“回炉造访”，并正确处理计数。

    1. 为什么它是安全的？

    方法 C：确认锁的获取和检查发生在同一个线程 RLock 是线程所有权锁。

    Redisson 的分布式锁模拟了 JDK 的 ReentrantLock 行为：

        计数机制：同一个线程多次获取同一个 key 的锁时，Redis 内部会维护一个计数器（Counter）。

        线程识别：Redisson 在 Redis 的 Hash 结构中记录了当前持有锁的 ConnectionId 和 ThreadId。

        解锁逻辑：每次调用 unlock()，计数器减 1。只有当计数器归零时，锁才会真正从 Redis 中被删除。

     */
    val key = key.trimToNull()
    ATAssert(key != null) { "err79463" }
    val lock = rdsClient.getLock(key!!)
    try {
        if (recordCnt) {
            AT2.recordCnt(TakaServerLogEvent.v2180_LockTry + "_$key")
        }
        lock.lock()
        if (recordCnt) {
            AT2.recordCnt(TakaServerLogEvent.v2180_LockGet + "_$key")
        }
        return job()
    } finally {
        if (lock.isHeldByCurrentThread()) {
            lock.unlock()
        } else {
            if (recordCnt) {
                AT2.recordCnt(TakaServerLogEvent.v2180_LockTimeout + "_$key")
            }
        }
    }
}