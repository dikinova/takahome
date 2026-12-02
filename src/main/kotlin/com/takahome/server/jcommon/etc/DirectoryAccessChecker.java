package com.takahome.server.jcommon.etc;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DirectoryAccessChecker {

    /**
     * 检查指定目录是否具备可读可写权限
     */
    public static boolean isDirectoryReadableAndWritable(File dir) {
        // 1. 基本校验：必须存在且是目录
        if (dir == null || !dir.exists() || !dir.isDirectory()) {
            return false;
        }

        // 2. 检查目录是否可读（尝试列出目录内容）
        File[] files = dir.listFiles();
        if (files == null) {
            // listFiles() 返回 null 说明缺乏读权限或发生了 I/O 错误
            return false;
        }

        // 3. 检查可写权限：尝试创建并删除一个临时测试文件
        Path testFile = null;
        try {
            // 在目标目录下创建伪随机名字的临时文件
            testFile = Files.createTempFile(dir.toPath(), ".perm_test_", ".tmp");
            return true;
        } catch (IOException e) {
            // 抛出 IOException 说明无写权限、磁盘已满或只读挂载
            return false;
        } finally {
            // 确保清理创建的测试文件
            if (testFile != null) {
                try {
                    Files.deleteIfExists(testFile);
                } catch (IOException ignored) {
                    // 忽略清理文件时的异常
                }
            }
        }
    }
}