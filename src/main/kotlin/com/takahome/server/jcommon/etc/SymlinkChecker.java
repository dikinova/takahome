package com.takahome.server.jcommon.etc;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class SymlinkChecker {

    public static boolean isSymlinkToMp4(File file) {
        if (file == null) {
            return false;
        }

        Path path = file.toPath();

        // 1. 判断是否是软链接 (Symbolic Link)
        if (!Files.isSymbolicLink(path)) {
            return false;
        }

        try {
            // 2. 读取软链接指向的“目标路径”
            // Files.readSymbolicLink 会返回实际的目标 Path
            Path realPath = Files.readSymbolicLink(path);
            
            // 如果目标是相对路径，转为绝对路径以确保完整性
            if (!realPath.isAbsolute()) {
                realPath = path.getParent().resolve(realPath).normalize();
            }

            // 3. 检查目标文件是否存在且是一个普通文件
            if (!Files.exists(realPath) || !Files.isRegularFile(realPath)) {
                return false;
            }

            // 4. 校验目标文件是否为 MP4 格式
            // 方式 A：判断 MIME 类型 (推荐)
//            String contentType = Files.probeContentType(realPath);
//            if (contentType != null && contentType.equalsIgnoreCase("video/mp4")) {
//                return true;
//            }

            // 方式 B：后备方案 - 检查文件后缀名（防止系统未能识别 MIME）
            String fileName = realPath.getFileName().toString().toLowerCase();
            return fileName.endsWith(".mp4");

        } catch (IOException e) {
            // 链接损坏（死链）或权限不足时会抛出异常
            return false;
        }
    }

    public static void main(String[] args) {
        File file = new File("/abc/my_video_link");
        boolean result = isSymlinkToMp4(file);
        System.out.println("是否是指向 MP4 的软链接: " + result);
    }
}