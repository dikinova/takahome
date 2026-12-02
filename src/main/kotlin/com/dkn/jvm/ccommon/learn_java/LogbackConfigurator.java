package com.dkn.jvm.ccommon.learn_java;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import org.slf4j.LoggerFactory;

public class LogbackConfigurator {

    public static void configureByProfile(String profile) {

        if (false) {
            LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
            try {
                JoranConfigurator configurator = new JoranConfigurator();
                configurator.setContext(context);
                context.reset();
                configurator.doConfigure(profile);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (false) {
            String configFile;
            switch (profile) {
                case "dev":
                    configFile = "classpath:_logback-dev.xml";
                    break;
                case "p95test":
                    configFile = "logback-p95test.xml";
                    break;
                case "prod":
                    configFile = "logback-prod.xml";
                    break;
                default:
                    configFile = "logback.xml";
            }

            System.setProperty("logback.configurationFile", configFile);
        }
    }
}