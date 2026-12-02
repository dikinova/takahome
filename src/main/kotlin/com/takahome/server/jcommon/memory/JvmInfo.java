package com.takahome.server.jcommon.memory;

import com.sun.management.HotSpotDiagnosticMXBean;

import java.lang.management.*;
import java.util.Locale;

public final class JvmInfo {

    private JvmInfo() {
    }

    public static String getJvmInfo() {
        StringBuilder sb = new StringBuilder();

        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
        HotSpotDiagnosticMXBean hotspot =
                ManagementFactory.getPlatformMXBean(
                        HotSpotDiagnosticMXBean.class
                );

        sb.append("========== JVM INFO ==========\n");

        // JVM
        sb.append("\n[JVM]\n");
        append(sb, "JVM Name", runtime.getVmName());
        append(sb, "JVM Version", runtime.getVmVersion());
        append(sb, "JVM Vendor", runtime.getVmVendor());
        append(sb, "Java Version", System.getProperty("java.version"));
        append(sb, "Java Runtime Version", System.getProperty("java.runtime.version"));
        append(sb, "Java Home", System.getProperty("java.home"));
        append(sb, "OS", System.getProperty("os.name"));
        append(sb, "OS Version", System.getProperty("os.version"));
        append(sb, "Architecture", System.getProperty("os.arch"));
        append(sb, "Available Processors",
                Runtime.getRuntime().availableProcessors());

        // JVM input arguments
        sb.append("\n[JVM INPUT ARGUMENTS]\n");

        for (String arg : runtime.getInputArguments()) {
            sb.append("  ").append(arg).append('\n');
        }

        // System properties
        sb.append("\n[SYSTEM PROPERTIES]\n");

        System.getProperties().stringPropertyNames()
                .stream()
                .sorted()
                .forEach(name ->
                        append(sb, name, System.getProperty(name))
                );

        // HotSpot diagnostic options
        if (hotspot != null) {
            sb.append("\n[HOTSPOT DIAGNOSTIC OPTIONS]\n");

            for (var option : hotspot.getDiagnosticOptions()) {
                append(sb, option.getName(), option.getValue());
            }
        }

        // Heap
        sb.append("\n[HEAP]\n");

        MemoryUsage heap = memory.getHeapMemoryUsage();

        appendMemory(sb, "Initial", heap.getInit());
        appendMemory(sb, "Used", heap.getUsed());
        appendMemory(sb, "Committed", heap.getCommitted());
        appendMemory(sb, "Max", heap.getMax());

        // Non heap
        sb.append("\n[NON HEAP]\n");

        MemoryUsage nonHeap = memory.getNonHeapMemoryUsage();

        appendMemory(sb, "Initial", nonHeap.getInit());
        appendMemory(sb, "Used", nonHeap.getUsed());
        appendMemory(sb, "Committed", nonHeap.getCommitted());
        appendMemory(sb, "Max", nonHeap.getMax());

        // GC
        sb.append("\n[GARBAGE COLLECTORS]\n");

        for (GarbageCollectorMXBean gc :
                ManagementFactory.getGarbageCollectorMXBeans()) {

            sb.append("  Name            : ")
                    .append(gc.getName())
                    .append('\n');

            sb.append("  Collection Count: ")
                    .append(gc.getCollectionCount())
                    .append('\n');

            sb.append("  Collection Time : ")
                    .append(gc.getCollectionTime())
                    .append(" ms\n");

            String[] pools = gc.getMemoryPoolNames();

            if (pools != null) {
                sb.append("  Memory Pools    : ");

                for (int i = 0; i < pools.length; i++) {
                    if (i > 0) {
                        sb.append(", ");
                    }
                    sb.append(pools[i]);
                }

                sb.append('\n');
            }

            sb.append('\n');
        }

        // Memory pools
        sb.append("[MEMORY POOLS]\n");

        for (MemoryPoolMXBean pool :
                ManagementFactory.getMemoryPoolMXBeans()) {

            sb.append("  ").append(pool.getName()).append('\n');

            MemoryUsage usage = pool.getUsage();

            if (usage != null) {
                appendMemory(sb, "    Init", usage.getInit());
                appendMemory(sb, "    Used", usage.getUsed());
                appendMemory(sb, "    Committed", usage.getCommitted());
                appendMemory(sb, "    Max", usage.getMax());
            }

            MemoryUsage peak = pool.getPeakUsage();

            if (peak != null) {
                appendMemory(sb, "    Peak Used", peak.getUsed());
                appendMemory(sb, "    Peak Committed", peak.getCommitted());
                appendMemory(sb, "    Peak Max", peak.getMax());
            }

            sb.append('\n');
        }

        sb.append("================================\n");

        return sb.toString();
    }

    private static void append(
            StringBuilder sb,
            String name,
            Object value
    ) {
        sb.append(String.format(
                Locale.ROOT,
                "  %-30s : %s%n",
                name,
                value
        ));
    }

    private static void appendMemory(
            StringBuilder sb,
            String name,
            long bytes
    ) {
        sb.append(String.format(
                Locale.ROOT,
                "  %-30s : %s (%d bytes)%n",
                name,
                formatBytes(bytes),
                bytes
        ));
    }

    private static String formatBytes(long bytes) {
        if (bytes < 0) {
            return "unlimited";
        }

        if (bytes < 1024) {
            return bytes + " B";
        }

        if (bytes < 1024L * 1024) {
            return String.format(
                    Locale.ROOT,
                    "%.2f KiB",
                    bytes / 1024.0
            );
        }

        if (bytes < 1024L * 1024 * 1024) {
            return String.format(
                    Locale.ROOT,
                    "%.2f MiB",
                    bytes / 1024.0 / 1024.0
            );
        }

        return String.format(
                Locale.ROOT,
                "%.2f GiB",
                bytes / 1024.0 / 1024.0 / 1024.0
        );
    }
}