package com.takahome.server.jcommon.memory;

import com.sun.management.HotSpotDiagnosticMXBean;

import java.lang.management.*;

public class JvmInfo2 {

    public static void printJvmInfo() {
        System.out.println("========== JVM INFO ==========");

        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
        HotSpotDiagnosticMXBean hotspot =
                ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);

        // JVM
        System.out.println("JVM Name       : " + runtime.getVmName());
        System.out.println("JVM Version    : " + runtime.getVmVersion());
        System.out.println("JVM Vendor     : " + runtime.getVmVendor());
        System.out.println("Java Version   : " + System.getProperty("java.version"));
        System.out.println("Java Home      : " + System.getProperty("java.home"));
        System.out.println("OS             : " + System.getProperty("os.name"));
        System.out.println("Architecture   : " + System.getProperty("os.arch"));

        // JVM 启动时的 command line
        System.out.println();
        System.out.println("JVM INPUT ARGUMENTS:");
        for (String arg : runtime.getInputArguments()) {
            System.out.println("  " + arg);
        }

        // 所有 HotSpot VM 参数
        System.out.println();
        System.out.println("HOTSPOT VM OPTIONS:");

        for (var option : hotspot.getDiagnosticOptions()) {
            try {
                System.out.printf(
                        "  %-45s = %s%n",
                        option.getName(),
                        option.getValue()
                );
            } catch (Exception e) {
                System.out.println("  " + option.getName());
            }
        }

        // Heap
        System.out.println();
        System.out.println("HEAP:");
        System.out.println("  Initial Heap  : " + memory.getHeapMemoryUsage().getInit());
        System.out.println("  Used Heap     : " + memory.getHeapMemoryUsage().getUsed());
        System.out.println("  Committed Heap: " + memory.getHeapMemoryUsage().getCommitted());
        System.out.println("  Max Heap      : " + memory.getHeapMemoryUsage().getMax());

        // GC
        System.out.println();
        System.out.println("GC:");
        for (GarbageCollectorMXBean gc :
                ManagementFactory.getGarbageCollectorMXBeans()) {

            System.out.println("  " + gc.getName());

            System.out.println("    Collections: " + gc.getCollectionCount());
            System.out.println("    Time       : " + gc.getCollectionTime() + " ms");
        }

        // Memory pools
        System.out.println();
        System.out.println("MEMORY POOLS:");

        for (MemoryPoolMXBean pool :
                ManagementFactory.getMemoryPoolMXBeans()) {

            System.out.println("  " + pool.getName());

            MemoryUsage usage = pool.getUsage();

            if (usage != null) {
                System.out.println("    Used     : " + usage.getUsed());
                System.out.println("    Committed: " + usage.getCommitted());
                System.out.println("    Max      : " + usage.getMax());
            }
        }

        System.out.println("================================");
    }
}