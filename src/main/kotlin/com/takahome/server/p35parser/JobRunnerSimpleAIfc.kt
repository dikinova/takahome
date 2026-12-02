package com.takahome.server.p35parser

import org.slf4j.Logger
import java.util.concurrent.ExecutorService
import kotlin.time.Duration

interface JobRunnerSimpleAIfc {

    /*
    在内部启动一个线程th。线程th名称为name

    同时以第一次延迟delay 循环周期period 循环调度执行job。

    在该类中每次不管是同步还是异步的方式运行job函数 都会记录最近10次运行的结束的时刻值。

    使用kotlin的coroutine框架实现该类。

    无论是用同步还是异步方式执行job，job都只能在线程th之中运行。（job是多线程不安全的函数）。

    每轮周期任务是否真实执行，也要考虑到debounce的效果。

     */
    fun start(
//        name: String,
        logger: Logger,
        executor:ExecutorService,

        delay: Duration,
        period: Duration,//如果执行job发生异常，则用logger记录
        job: (String) -> String,
    )

    /*
    在线程th之中，同步运行一次job 并等待job的返回值

    如果线程th此时正在运行其他job，则等待其他任务完成之后再运行job。此时调用线程将blocking。

    同步调用不能忽略，必须忽略deounce。

     */
    fun runSync(jobPara: String): String

    /*
    在线程th之中，异步运行一次job。调用线程不等待其真正运行开始，立即直接返回。

    内部实现上，不保证一定运行job。只能保证起码检查一次是否达到运行的条件。
        在线程th之中，真正运行job之前，需要判断th之中最近20秒内，是否刚刚运行过一次job。
        如果是，则忽略该次掉用。
        这个时间对比行为的发生时刻，不是外部线程调用runAsync的时刻，而是th线程真正准备run job的开始阶段。

    另外，这里的 last10EndTimes 实际上已经不只是“记录历史”了，还承担了 runAsync() 的 rate-limit / debounce 功能。以你目前的设计，它记录的是“所有 job 的结束时间”，包括 runSync() 和周期 job；如果这是你的本意，那么现在是正确的。如果你只希望 runAsync() 自己受 ignoreDuration 限制，那就需要另外保存一个 lastAsyncEndTime。

     */
    fun runAsync(jobPara: String): Unit


    companion object {
        val paraDefault = "__InnerParaDefault"

    }


}