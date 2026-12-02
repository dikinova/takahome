package com.takahome.server.jcommon.memory;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;

public class MemoryChecker {
    public static long printPeakHeapMemory() {
        /*
        这是实际report中打印的数据。
         */
        long totalPeakHeap = 0;
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            if (pool.getType() == java.lang.management.MemoryType.HEAP) {
                // getPeakUsage() 返回的是该内存池自 JVM 启动以来的最高占用，而非当前占用
                totalPeakHeap += pool.getPeakUsage().getUsed();
            }
        }
//        System.out.println("JVM 堆内存历史峰值: " + (totalPeakHeap / 1024 / 1024) + " MB");
        return totalPeakHeap;
    }
}