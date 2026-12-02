package com.dkn.jvm.bcommon.memory


object MemoryInfo {

    /*
    # Java 10+ 默认启用容器支持
# 默认 -Xmx = 容器内存限制的 1/4

可以的。通过 -XX:MaxRAMPercentage=70.0 这个JVM参数，就能轻松实现将最大堆内存设置为容器内存的70%


     */


    @JvmStatic
    fun main(args: Array<String>) {
        jvm_current_memory_info()


    }

    fun jvm_current_memory_info(verbose: Boolean = false): JvmMemory {
        val runtime = Runtime.getRuntime()
        val totalMemory = runtime.totalMemory() // JVM当前分配的堆内存总量（字节）
        val freeMemory = runtime.freeMemory() // JVM中未使用的内存（字节）
        val maxMemory = runtime.maxMemory() // JVM能分配的最大堆内存（字节）

        /*
         // 实际已使用内存
        包括了已经不可达、但尚未被 GC 回收的对象所占用的空间。所以这个数据价值不是很高。
         */
        val usedMemory = totalMemory - freeMemory

//        System.out.printf("默认最大堆内存: %d MB%n", maxMemory / 1024 / 1024);
        if (verbose) {
            System.out.printf("Total Memory: %.2f MB%n", totalMemory / 1024.0 / 1024.0)
            System.out.printf("Used Memory: %.2f MB%n", usedMemory / 1024.0 / 1024.0)
            System.out.printf("Max Memory: %.2f MB%n", maxMemory / 1024.0 / 1024.0)
        }
        val r = JvmMemory(maxMemory = maxMemory, capMemory = totalMemory, usedMemory = usedMemory)
        if (verbose) {
            println(r.to_simplestr())
        }
        return r
    }
}
