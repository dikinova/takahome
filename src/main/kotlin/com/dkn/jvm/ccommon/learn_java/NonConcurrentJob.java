package com.dkn.jvm.ccommon.learn_java;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

// 使用 @DisallowConcurrentExecution 注解防止并发执行
//@DisallowConcurrentExecution
public class NonConcurrentJob implements Job {
    public static AtomicInteger cmdid = new AtomicInteger(0);


    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        try {
            var id = cmdid.getAndIncrement();

            System.out.println("" + id + " Job开始执行: " + new Date() + " - " + context.getFireInstanceId());

            // 模拟长时间运行的任务（5-15秒随机时间）
            int sleepTime = 5000 + (int) (Math.random() * 10000);
            System.out.println("本次执行需要: " + sleepTime / 1000 + "秒");

            Thread.sleep(sleepTime);

            System.out.println("" + id + " Job执行完成: " + new Date());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new JobExecutionException("Job被中断", e);
        }
    }
}
