package com.dkn.jvm.bcommon;

public class OSUtils {
    private static final String OS = System.getProperty("os.name").toLowerCase();

    public static boolean isLinux() {
        return OS.contains("linux");
    }

    public static boolean isWindows() {
        return OS.contains("windows");
    }

    public static boolean isMac() {
        return OS.contains("mac");
    }
}
