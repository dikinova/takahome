package com.takahome.server.jcommon.etc;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.InputStream;

public class LogInitializer {

    /**
     * 根据外部/绝对路径下的 XML 文件初始化 Logback
     */
    public static void initByFilePath(String xmlFilePath) {
        File configFile = new File(xmlFilePath);
        if (!configFile.exists()) {
            throw new IllegalArgumentException("日志配置文件不存在: " + xmlFilePath);
        }

        // 1. 获取当前 SLF4J 的 LoggerContext 实例
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();

        try {
            // 2. 创建 JoranConfigurator 对象
            JoranConfigurator configurator = new JoranConfigurator();
            configurator.setContext(context);

            // 3. 重置 context，清空之前默认加载的配置
            context.reset();

            // 4. 解析并加载新的 XML 配置文件
            configurator.doConfigure(configFile);
            
            System.out.println("Logback 配置成功加载自: " + xmlFilePath);
        } catch (JoranException e) {
            // 配置文件解析失败时的处理
            e.printStackTrace();
        }
    }

    /**
     * 根据 Classpath 路径下的 XML 文件初始化 Logback
     */
    public static void initLogbackByClasspath(String resourceName) {
        /*

ClassLoader.getResourceAsStream 的标准逻辑是：寻找类路径下的资源，路径默认就是从 Classpath 根位置开始算的，不需要也不支持 classpath: 前缀；同时传入的字符串如果是以 / 开头，部分 ClassLoader 实现（如某些容器或模块化加载器）会将其视作非法路径而返回 null。

src/com.takahome.installer.main/resources/
├── logback-dev.xml
└── log/
    └── logback-prod.xml

// 使用正斜杠 "/" 分隔子目录
LogInitializer.initByClasspath("log/logback-prod.xml");

         */
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();

        try (InputStream inputStream = LogInitializer.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("找不到资源文件: " + resourceName);
            }

            JoranConfigurator configurator = new JoranConfigurator();
            configurator.setContext(context);
            context.reset();
            
            // 使用 InputStream 进行配置加载
            configurator.doConfigure(inputStream);
            
            System.out.println("Logback 配置成功加载自 Classpath: " + resourceName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}