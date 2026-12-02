package com.dkn.jvm.bcommon.etc;

import org.buildobjects.process.ProcBuilder;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ProcBuilderExample {
    public static void main(String[] args) {
        try {
            new ProcBuilder("ls")
                .withArgs("-l", "/usr/local") // 替换为你想要测试的命令和路径
                .withOutputConsumer(inputStream -> {
                    // 使用 BufferedReader 包装 InputStream 以便逐行处理
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                        String line;
                        System.out.println("开始消费进程输出：");
                        while ((line = reader.readLine()) != null) {
                            // 在这里处理每一行，例如打印、过滤或存入列表
                            System.out.println("[实时输出] " + line);
                        }
                    }
                })
                .run(); // 执行进程

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}