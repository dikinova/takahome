package com.dkn.jvm.ccommon.learn_java;

import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

public class NonConcurrentScheduler {

    public static void main(String[] args) throws SchedulerException {
        Scheduler scheduler = StdSchedulerFactory.getDefaultScheduler();

        // 定义JobDetail
        JobDetail job = JobBuilder.newJob(NonConcurrentJob.class)
                .withIdentity("nonConcurrentJob", "group1")
                .build();

        // 定义触发器 - 每小时执行一次
        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity("hourlyTrigger", "group1")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(7)
//                        .withIntervalInHours(1)
                        .repeatForever())
                .startNow() // 立即开始
                .build();

        scheduler.start();
        scheduler.scheduleJob(job, trigger);

        System.out.println("调度器已启动，每小时执行一次，但禁止并发执行");

        // 保持程序运行
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                scheduler.shutdown();
                System.out.println("调度器已关闭");
            } catch (SchedulerException e) {
                e.printStackTrace();
            }
        }));
    }
}