package com.dkn.jvm.bcommon.file.scan;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileStatExample {
    public static void main(String[] args) {
        Path path = Paths.get("/etc/passwd");
        
        try {
            // 获取 st_dev (设备 ID)
            long stDev = (long) Files.getAttribute(path, "unix:dev");
            System.out.println("st_dev (设备ID): " + stDev);
            
            // 获取 st_ino (inode 号)
            long stIno = (long) Files.getAttribute(path, "unix:ino");
            System.out.println("st_ino (inode号): " + stIno);


            /*
// 一次性获取 "unix" 视图下的所有属性
Map<String, Object> attrs = Files.readAttributes(path, "unix:*");

long stDev = (long) attrs.get("dev");
long stIno = (long) attrs.get("ino");

             */

            
        } catch (IOException e) {
            e.printStackTrace();
        } catch (UnsupportedOperationException e) {
            System.out.println("当前文件系统不支持获取 inode 信息");
        }
    }
}