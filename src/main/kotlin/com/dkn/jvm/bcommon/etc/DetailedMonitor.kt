package com.dkn.jvm.bcommon.etc

import com.sun.management.OperatingSystemMXBean
import java.lang.management.ManagementFactory

class DetailedMonitor {
    private val memoryMXBean = ManagementFactory.getMemoryMXBean()
    private val osMXBean = ManagementFactory.getOperatingSystemMXBean() as OperatingSystemMXBean
    
    fun getDetailedMemory() {
        // 堆内存详情
        val heapUsage = memoryMXBean.heapMemoryUsage
        val used = heapUsage.used
        val committed = heapUsage.committed
        val max = heapUsage.max
        
        // 非堆内存
        val nonHeapUsage = memoryMXBean.nonHeapMemoryUsage
        
        // 系统CPU负载
        val systemLoad = osMXBean.systemLoadAverage
    }
}