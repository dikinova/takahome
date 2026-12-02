package com.dkn.jvm.ccommon.learn_java;

import org.apache.commons.codec.digest.DigestUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CodecMD5 {

    /**
     * 使用 Apache Commons Codec
     */
    public static String calculateMD5(Path filePath) throws IOException {
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            return DigestUtils.md5Hex(inputStream);
        }
    }

    /**
     * 使用 Commons Codec 带缓冲区
     */
    public static String calculateMD5WithCommonsBuffered(Path filePath) throws IOException {
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            return DigestUtils.md5Hex(inputStream);
        }
    }

    public static void main(String[] args) {

        {
//            InputStream in ;
//
//            byte[] first100 = in.readNBytes(100);
// 后续 in 还可以继续读剩余的数据

        }


        try {
            Path filePath = Paths.get("example.txt");

            long startTime = System.currentTimeMillis();
            String md5 = calculateMD5(filePath);
            long endTime = System.currentTimeMillis();

            System.out.println("MD5: " + md5);
            System.out.println("Commons Codec 耗时: " + (endTime - startTime) + "ms");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}