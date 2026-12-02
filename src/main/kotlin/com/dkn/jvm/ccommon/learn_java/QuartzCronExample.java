package com.dkn.jvm.ccommon.learn_java;

import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

public class QuartzCronExample {

    // 定义任务类
//    @DisallowConcurrentExecution
    public static class MyJob implements Job {

        AtomicInteger cmd = new AtomicInteger(0);

        @Override
        public void execute(JobExecutionContext context) throws JobExecutionException {
            var id = cmd.getAndIncrement();
            System.out.println("" + id + " Quartz Job执行 start: " + new Date() + " " + id);
            try {
                Thread.sleep(1000L * 3);
                System.out.println("" + id + " Quartz Job执行 end: " + new Date());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }


        }
    }

    public static void main(String[] args) throws SchedulerException {
        // 1. 创建调度器
        Scheduler scheduler = StdSchedulerFactory.getDefaultScheduler();

        // 2. 创建任务详情
        JobDetail job = JobBuilder.newJob(MyJob.class)
                .withIdentity("myJob", "group1")
                .build();

        // 3. 创建Cron触发器
        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity("myTrigger", "group1")
                .withSchedule(CronScheduleBuilder.cronSchedule("0/2 * * * * ?")) // 每5秒执行一次
                .build();

        // 4. 启动调度器并安排任务
        scheduler.start();
        scheduler.scheduleJob(job, trigger);

        // 5. 保持程序运行
        try {
            Thread.sleep(60000); // 运行1分钟
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // 6. 关闭调度器
        scheduler.shutdown();
    }
}