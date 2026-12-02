package com.dkn.z_taka_etc1.p42etc.etc;

import com.takahome.server.p33download.zetc.DownVideoV100Job;
import com.takahome.server.p33download.zetc.FetchYtbChannelNotifierJob;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

import static com.takahome.server.z_taka_etc3.etc.Cron_fetch_job_schedulerKt.cron_fetch_job_scheduler;


public class NonConcurrentSchedulerZqdOutdated {

    public static void start_downvideo_job(int secs) throws SchedulerException {
        Scheduler scheduler = StdSchedulerFactory.getDefaultScheduler();

        // 定义JobDetail
        JobDetail job_main = JobBuilder.newJob(DownVideoV100Job.class)
                .withIdentity("mjob")
                .build();

        // 定义触发器 - 每周期执行一次
        Trigger trigger_main = TriggerBuilder.newTrigger()
                .withIdentity("mtrigger")
                .withSchedule(
                        SimpleScheduleBuilder.simpleSchedule()
                                .withIntervalInSeconds(secs)
                                .repeatForever())
                .startNow() // 立即开始
                .build();

        // 定义JobDetail
        JobDetail job_fetch = JobBuilder.newJob(FetchYtbChannelNotifierJob.class)
                .withIdentity("fjob")
                .build();

        // 定义触发器 - 每周期执行一次
        Trigger trigger_fetch = TriggerBuilder.newTrigger()
                .withIdentity("ftrigger")
                .withSchedule(cron_fetch_job_scheduler())
                .build();

        scheduler.start();
        scheduler.scheduleJob(job_main, trigger_main);
        scheduler.scheduleJob(job_fetch, trigger_fetch);

        System.out.println("调度器已启动，禁止并发执行 间隔" + secs + "s");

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