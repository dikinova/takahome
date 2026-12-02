package com.takahome.server.p35parser

import kotlinx.coroutines.*
import org.slf4j.Logger
import java.util.*
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class JobRunnerSimpleA(
    val debounceDuration: Duration = 30.seconds,
) : JobRunnerSimpleAIfc {

    private lateinit var executor: ExecutorService
    private lateinit var dispatcher: CoroutineDispatcher
    private lateinit var scope: CoroutineScope

    private lateinit var logger: Logger
    private lateinit var job: (String) -> String

//    private lateinit var threadName: String


    /*
     * 最近 10 次 job 完成时间。
     *
     * 这个集合只在线程 th 中访问，因此不需要 synchronized。
     *
     * 你这里实际上是一个典型的固定长度队列 / 滑动窗口
     * 没有内部的随机访问。
     * 只是从两端进行增加或者移除。适合队列语义。
     * 从实际的性能上 目前只有10个元素 跟ArrayList其实没有差别的。如果元素数量增多，则会明显差别。
     */
    private val last10EndTimes = ArrayDeque<Long>(10)

    @Volatile
    private var started = false

    override fun start(
//        name: String,
        logger: Logger,
        executor: ExecutorService,
        delay: Duration,
        period: Duration,
        job: (String) -> String,
    ) {
        check(!started) {
            "JobRunnerSimpleA has already been started"
        }

        this.logger = logger
        this.job = job
//        this.threadName = name

        /*
         * 这里创建的 Executor 只有一个线程。
         *
         * 因此所有 coroutine 最终都只能运行在这个线程 th 上。
         */
//        val threadCreated = CountDownLatch(1)
        this.executor = executor
//        executor = Executors.newSingleThreadExecutor { runnable ->
//            check(!started) { "err58452" }//不允许重复创建线程
//            dedicatedThread = Thread(runnable, name)
//            threadCreated.countDown()
//            dedicatedThread
//        }
        executor.execute {
            logger.debug("step84650 force create this thread")
        }
        /*
        在一个线程调用 countDown() 之前发生的操作，对另一个成功从 await() 返回的线程可见。
         */
//        threadCreated.await()

        dispatcher = executor.asCoroutineDispatcher()

        scope = CoroutineScope(
            SupervisorJob() + dispatcher
        )

        started = true
        //至此 服务状态已经启动完毕。

        /*
         * 周期任务。
         *
         * 第一次执行前等待 delay。
         * 每次 job 完成后，再等待 period。
         */
        scope.launch {
            delay(delay)

            while (isActive) {
                try {
                    // 因为走async接口 每次内部周期运行 也会被检查是否debounce
                    runAsync(JobRunnerSimpleAIfc.paraDefault)
                } catch (_: Throwable) {
                    // executeJob 已经记录日志
                }

                delay(period)
            }
        }
    }


    override fun runSync(jobPara: String): String {
        check(started) {
            "JobRunnerSimpleA has not been started"
        }
        /*
         * 如果调用者本身就是 th，则不能 runBlocking + await，
         * 否则会出现自己等待自己的死锁。
         */
//        check(Thread.currentThread() !== dedicatedThread) {
//            "runSync() cannot be called from the job thread"
//        }

        /*
         * CompletableFuture/Future 的方式比较直接：
         *
         * 1. 把 job 提交给唯一线程
         * 2. 当前调用线程阻塞等待
         * 3. job 一定在线程 th 中执行
         */
        val future = executor.submit<String> {
            executeJob(jobPara)
        }

        return try {
            future.get()
        } catch (e: ExecutionException) {
            throw e.cause ?: e
        }
    }

    override fun runAsync(jobPara: String) {
        check(started) {
            "JobRunnerSimpleA has not been started"
        }

        /*
         * launch 本身不会等待 job 执行。
         *
         * 真正的判断和 enqueue 都发生在线程 th 中。
         * 因此多个外部线程同时调用 runAsync 时不会发生竞态。
         */
        scope.launch {
            val now = System.currentTimeMillis()

            /*
             * 如果最近 20 秒内已经有 job 完成，则忽略。
             */
            val last = last10EndTimes.peekLast()

            if (last != null && now - last < debounceDuration.inWholeMilliseconds) {
                return@launch
            }

            executeJob(jobPara)
        }
    }

    /**
     * 真正执行 job。
     *
     * 这个函数只能从 dispatcher / executor 对应的唯一线程调用。
     */
    private fun executeJob(jobPara: String): String {
//        check(Thread.currentThread() === currentJobThread()) {
//            "job must run on the dedicated job thread"
//        }

        return try {
            logger.debug("step26916 run job begin")
            job(jobPara)
        } catch (e: Throwable) {
            logger.error("Job execution failed", e)

            /*
             * 这里继续抛出异常。
             *
             * 对周期任务来说，SupervisorJob 可以防止整个 scope
             * 因为一个 job 异常而取消。
             *
             * 对 runSync 来说，异常会传回调用者。
             */
            throw e
        } finally {
            /*
             * 不管 job 正常结束还是异常结束，都记录结束时间。
             */
            logger.debug("step26916 run job end")

            val now = System.currentTimeMillis()

            last10EndTimes.addLast(now)

            while (last10EndTimes.size > 10) {
                last10EndTimes.removeFirst()
            }
        }
    }

    /**
     * 返回当前 CoroutineDispatcher 所使用的线程。
     *
     * 由于 executor 是 single-thread executor，
     * 这里只需要保存/识别线程即可。
     */
//    private lateinit var dedicatedThread: Thread

//    private fun currentJobThread(): Thread {
//        return dedicatedThread
//    }
}