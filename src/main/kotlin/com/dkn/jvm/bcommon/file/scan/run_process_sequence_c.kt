package com.dkn.jvm.bcommon.file.scan

import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT2.Companion.log_error
import com.dkn.jvm.dcommon.AT2.Companion.log_warn
import com.dkn.jvm.server.process.run_process_c
import java.util.concurrent.LinkedBlockingQueue

/**
 * 将进程输出转换为同步的 Sequence
 */
fun run_process_sequence_c(
    scanFilter: IScanFilesFilterB,
): Sequence<String> {
    // 1. 创建阻塞队列。设置容量防止进程输出过快压垮内存
    val queue = LinkedBlockingQueue<String>(1024 * 1)

    // 2. 定义一个特殊的“结束标记”（Poison Pill），用于通知 Sequence 停止迭代
    // 使用新的 Object 实例确保唯一性，避免进程刚好输出了一模一样的字符串
    val DONE_MARKER = "---PROCEES_FINISH_SIGNAL_${System.nanoTime()}---"

    // 3. 启动后台线程执行外部进程
    val producerThread = Thread {
        try {
            run_process_c(
                cmd = find_cmdstr_B(
                    dir = scanFilter.scan_dir.absolutePath,
                    find_cons = scanFilter.find_cmd_cons,
                    lmt = null
                ),
                verbose = false,
                timeoutMillis = scanFilter.timeoutMillis,
                onStdout = { ln ->
                    // 阻塞式放入：如果队列满了，进程读取会暂停（天然的背压控制）
                    queue.put(ln)
                },
                onStderr = { ln ->
                    // 错误处理逻辑
                    AT2.recordCnt("ERR27121-seq")
                    log_warn("warn42710 $ln")
                }
            )
        } catch (e: Exception) {
            log_error("Process execution error $e")
        } finally {
            // 无论进程执行成功还是崩溃，必须放入结束标记
            queue.put(DONE_MARKER)
        }
    }

    producerThread.name = "process-output-reader"
    producerThread.isDaemon = true // 设为守护线程，确保主程序退出时它也会关闭
    producerThread.start()

    // 4. 返回 Sequence。当用户调用 forEach 或 map 时，这里的逻辑才会执行
    return sequence {
        try {
            while (true) {
                // 阻塞等待队列中的数据
                val line = queue.take()

                // 检查是否为结束标记
                if (line === DONE_MARKER) {
                    break
                }

                // 交付数据给 Sequence 使用者
                yield(line)
            }
        } finally {
            // 如果 Sequence 迭代器被提前关闭（例如使用了 .take(5)）
            // 可以在这里做一些清理逻辑
        }
    }
}