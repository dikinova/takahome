package com.dkn.jvm.ccommon.learn_java;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import org.slf4j.LoggerFactory;

public class LogbackLoader {
    //    LogbackLoader.load("/_logback-dev.xml");
    public static void load(String resource) throws Exception {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        context.reset();

        // 从 classpath 加载（jar 内文件）
        try (var is = LogbackLoader.class.getResourceAsStream(resource)) {
            if (is == null) {
                throw new IllegalArgumentException("Config not found: " + resource);
            }
            configurator.doConfigure(is);
        }
    }
}
