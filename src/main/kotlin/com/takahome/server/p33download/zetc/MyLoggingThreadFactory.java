package com.takahome.server.p33download.zetc;

import com.dkn.jvm.dcommon.AT2;

import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class MyLoggingThreadFactory implements ThreadFactory {
    private final ThreadFactory defaultFactory = Executors.defaultThreadFactory();

    @Override
    public Thread newThread(Runnable r) {
        Thread thread = defaultFactory.newThread(r);
        thread.setUncaughtExceptionHandler((t, e) -> {
            AT2.Companion.getLogger()
                    .error("err88659 Uncaught exception in scheduled task from thread: {}", t.getName(), e);
        });
        return thread;
    }
}