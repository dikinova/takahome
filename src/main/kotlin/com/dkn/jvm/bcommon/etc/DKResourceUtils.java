package com.dkn.jvm.bcommon.etc;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class DKResourceUtils {

    /**
     * 检查资源文件是否存在
     */
    public static boolean resourceExists(String path) {
        return DKResourceUtils.class.getClassLoader().getResource(path) != null;
    }

    /**
     * 读取资源文件为InputStream
     */
    public static InputStream getResourceAsStream(String path) throws IOException {
        InputStream stream = DKResourceUtils.class.getClassLoader().getResourceAsStream(path);
        if (stream == null) {
            throw new IOException("Resource not found: " + path);
        }
        return stream;
    }

    /**
     * 读取资源文件为字符串
     */
    public static String readAsString(String path) throws IOException {
        try (InputStream inputStream = getResourceAsStream(path);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            var r = content.toString();
//            assert !r.isEmpty();
            return r;
        }
    }

    /**
     * 读取资源文件为字节数组
     */
    public static byte[] readAsBytes(String path) throws IOException {
        try (InputStream inputStream = getResourceAsStream(path);
             ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {

            int nRead;
            byte[] data = new byte[1024];
            while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            return buffer.toByteArray();
        }
    }

    /**
     * 读取资源文件为行列表
     */
    public static List<String> readAsLines(String path) throws IOException {
        List<String> lines = new ArrayList<>();
        try (InputStream inputStream = getResourceAsStream(path);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    /**
     * 读取Properties文件
     */
    public static Properties readProperties(String path) throws IOException {
        Properties props = new Properties();
        try (InputStream inputStream = getResourceAsStream(path)) {
            props.load(inputStream);
        }
        return props;
    }
}