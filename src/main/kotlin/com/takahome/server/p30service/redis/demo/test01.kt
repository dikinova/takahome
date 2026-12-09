package com.takahome.server.p30service.redis.demo

import com.dkn.jvm.bcommon.appLogger
import com.takahome.server.p33download.appCtx
import org.redisson.api.RTopic
import org.redisson.api.listener.MessageListener
import java.io.File
import java.util.concurrent.*
import java.util.function.BiConsumer


/*

完成一个下载 发布一个事件

taka.video

id：String
ok:Boolean
dir:File




 */


data class VideoEvent(
    val id: String,
    val ok: Boolean,
    val dir: File
) {

}

interface RedisMsgHandlerIfc {


    val topicTakaVideo get() = "taka.video"

    fun pubVideoEvent(ve: VideoEvent) {
        val client = appCtx.redisClient
        val topic: RTopic = client.getTopic(topicTakaVideo)
        val log = appLogger

        topic.publishAsync(ve)
            .whenComplete(BiConsumer { count: Long?, error: Throwable? ->
                if (error != null) {
                    log.error("Publish failed", error)
                } else {
                    log.trace("Message published, receivers={}", count)
                }
            })
    }

    fun subscribeVideoEvent(consumer: (CharSequence, VideoEvent) -> Unit) {
        val log = appLogger
        val client = appCtx.redisClient
        val topic: RTopic = client.getTopic(topicTakaVideo)

        topic.addListenerAsync<VideoEvent>(
            VideoEvent::class.java,
            MessageListener { channel: CharSequence, message: VideoEvent ->

                consumer(channel, message)
                // 这里只负责接收消息和提交任务
//                executor.execute(Runnable {
//                    try {
////                    processMessage(message)
//                    } catch (e: Exception) {
//                        log.error("Event processing failed", e)
//                    }
//                })
            }
        ).whenComplete(BiConsumer { id: Int?, error: Throwable? ->
            if (error != null) {
                log.error("Subscribe failed", error)
            } else {
//                listenerId = id!!
//                log.info("Subscribed, listenerId={}", id)
            }
        })
    }


    companion object {


        val redisHandler: RedisMsgHandlerIfc by lazy {
            object : RedisMsgHandlerIfc {}
        }


        private val executor: ExecutorService = ThreadPoolExecutor(
            4,
            4,
            0L,
            TimeUnit.MILLISECONDS,
            ArrayBlockingQueue<Runnable?>(1000),
            ThreadPoolExecutor.AbortPolicy()
        )

    }


}

fun publish(message: String?) {
    val client = appCtx.redisClient

    val topic: RTopic = client.getTopic("CHANNEL")
    val log = appLogger

    topic.publishAsync(message)
        .whenComplete(BiConsumer { count: Long?, error: Throwable? ->
            if (error != null) {
                log.error("Publish failed", error)
            } else {
                log.debug(
                    "Message published, receivers={}",
                    count
                )
            }
        })
}


fun faaa() {

    val client = appCtx.redisClient

//    val connection: StatefulRedisConnection<String?, String?> =
//        client.connect()
//
//    val commands: RedisAsyncCommands<String?, String?> =
//        connection.async()
//
//
//// 异步发送，不等待订阅者处理
//    commands.publish(
//        "task-events",
//        "{\"taskId\":\"task-001\"}"
//    )
}


private val executor = Executors.newFixedThreadPool(4)

private const val CHANNEL = "takahome.events"

private var listenerId = 0

fun subscribe() {
    val log = appLogger

    val client = appCtx.redisClient

    val topic: RTopic = client.getTopic(CHANNEL)

    topic.addListenerAsync<String?>(
        String::class.java,
        MessageListener { channel: CharSequence?, message: String? ->

            // 这里只负责接收消息和提交任务
            executor.execute(Runnable {
                try {
//                    processMessage(message)
                } catch (e: Exception) {
                    log.error("Event processing failed", e)
                }
            })
        }
    ).whenComplete(BiConsumer { id: Int?, error: Throwable? ->
        if (error != null) {
            log.error("Subscribe failed", error)
        } else {
            listenerId = id!!
            log.info("Subscribed, listenerId={}", id)
        }
    })
}