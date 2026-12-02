package com.takahome.server.p30service.web.etc;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PathUtils {

    // 将 UTF-8 字节串直接转成 URI 路径，避开 JVM 默认字符集的解析拦截
    public static Path getUtf8Path(String pathStr) {
        // 强制转换为 UTF-8 规范路径
        //zqd 这个函数是ai给出。但我认为这个函数其实没有任何作用。
        byte[] bytes = pathStr.getBytes(StandardCharsets.UTF_8);
        String utf8CleanStr = new String(bytes, StandardCharsets.UTF_8);
        return Paths.get(utf8CleanStr);
    }


    public static String sanitizeFilename(String filename) {
        if (filename == null) return null;
        
        // 1. 替换不可见/非标准空格字符（如 \u00A0）为普通空格
        String clean = filename.replace('\u00A0', ' ');
        
        // 2. 移除或替换 OS 保留字符: ? * : " < > |
        clean = clean.replaceAll("[?:*\"<>|]", "_");
        
        // 3. 移除其他不可见的控制字符
        clean = clean.replaceAll("[\\p{Cntrl}]", "");
        
        return clean;
    }

    public static void main(String[] args) {
        String rawFilename = "tt-Lazy Girl s Burnt Pie + Three Little Pigs + Sweet Porridge \u00A0?_s-854x480.mp4";
        String safeFilename = sanitizeFilename(rawFilename);
        
        // 此时生成的 Path 不会再报错
        Path path = Paths.get("/ytb_video/_tmp/work", safeFilename);
        System.out.println("Safe Path: " + path);
    }
}