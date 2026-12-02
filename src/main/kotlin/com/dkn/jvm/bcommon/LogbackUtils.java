package com.dkn.jvm.bcommon;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.ConsoleAppender;
import org.slf4j.LoggerFactory;

public class LogbackUtils {
    public static void init_simple_a() {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();

        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern("[%d{HH:mm:ss}] %-5level %logger{36} - %msg%n");
        encoder.start();

        ConsoleAppender appender = new ConsoleAppender();
        appender.setContext(context);
        appender.setEncoder(encoder);
        appender.start();

        Logger root = (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        root.addAppender(appender);
        root.setLevel(ch.qos.logback.classic.Level.DEBUG);
    }

    public static void init_simple_trace() {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();

        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern("[%d{HH:mm:ss}] %-5level %logger{36} - %msg%n");
        encoder.start();

        ConsoleAppender appender = new ConsoleAppender();
        appender.setContext(context);
        appender.setEncoder(encoder);
        appender.start();

        Logger root = (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        root.addAppender(appender);
        root.setLevel(Level.TRACE);
    }


}
