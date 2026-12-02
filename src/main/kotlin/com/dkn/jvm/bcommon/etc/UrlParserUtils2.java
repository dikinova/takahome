package com.dkn.jvm.bcommon.etc;

import javax.annotation.Nullable;
import java.net.MalformedURLException;
import java.net.URL;

/*
 https://youtu.be/7EtchcLFkUM?si=e0UI39I9m58Q6Rcc
 使用java URL类解析 去掉后面的parameter部分 如何做到


 */
public class UrlParserUtils2 {

    @Nullable
    public static String removeParameters(String originalUrl) {
        try {
            // 1. 创建 URL 对象进行解析
            URL url = new URL(originalUrl);
            
            // 2. 构造 StringBuilder 用于构建新 URL
            StringBuilder cleanedUrl = new StringBuilder();

            // 3. 添加协议部分 (Protocol)
            cleanedUrl.append(url.getProtocol()).append("://");

            // 4. 添加主机名部分 (Host)
            cleanedUrl.append(url.getHost());

            // 5. 处理端口号 (Port)
            // 如果端口不是默认端口（HTTP:80, HTTPS:443），则需要包含它
            int port = url.getPort();
            if (port != -1) {
                cleanedUrl.append(":").append(port);
            }

            // 6. 添加路径部分 (Path)
            // 路径部分包含视频ID，例如 "/7EtchcLFkUM"
            cleanedUrl.append(url.getPath());

            return cleanedUrl.toString();

        } catch (MalformedURLException e) {
            // 处理 URL 格式不正确的情况
            e.printStackTrace();
            return null;//"Error: Invalid URL format.";
        }
    }

    public static void main(String[] args) {
        String originalUrl = "https://youtu.be/7EtchcLFkUM?si=e0UI39I9m58Q6Rcc";
        String cleanedUrl = removeParameters(originalUrl);

        System.out.println("原始 URL: " + originalUrl);
        System.out.println("清理后的 URL: " + cleanedUrl);
    }
}