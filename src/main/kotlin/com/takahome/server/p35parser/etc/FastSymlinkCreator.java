package com.takahome.server.p35parser.etc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class FastSymlinkCreator {

    public static String sanitizeFilename(String filename) {
        // Replaces illegal path characters with an underscore
        return filename.replaceAll("[?:*\"<>|]", "_");
    }


    public static void main(String[] args) throws InterruptedException {
        int totalLinks = 500_000;
        int threadCount = 10; // 匹配 CPU 物理核心数
        int chunkSize = totalLinks / threadCount;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Path target = Paths.get("/target/path/file.txt");

        long startTime = System.currentTimeMillis();

        for (int t = 0; t < threadCount; t++) {
            final int threadId = t;
            executor.submit(() -> {
                int start = threadId * chunkSize;
                int end = (threadId == threadCount - 1) ? totalLinks : start + chunkSize;

                for (int i = start; i < end; i++) {
                    // 如果链接全在一个目录下，锁竞争依然存在；
                    // 如果能按线程分散到子目录（如 /abc/dir_0/link_i），速度会更快！
                    Path link = Paths.get("/abc/link_" + i);
                    try {
                        Files.createSymbolicLink(link, target);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.HOURS);

        System.out.println("耗时: " + (System.currentTimeMillis() - startTime) + " ms");
    }
}