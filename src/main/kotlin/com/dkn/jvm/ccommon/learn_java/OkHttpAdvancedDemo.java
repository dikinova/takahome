package com.dkn.jvm.ccommon.learn_java;

import okhttp3.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class OkHttpAdvancedDemo {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public static void main(String[] args) throws Exception {

        // ================================
        // 1️⃣ 创建 OkHttpClient（带代理 + 超时配置）
        // ================================
        Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("127.0.0.1", 7890)); // 可选
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .proxy(proxy) // 如果不需要代理，可以删掉这行
                .build();

        // ================================
        // 2️⃣ 上传 JSON 数据（POST）
        // ================================
        String jsonBody = """
                {
                  "user": "test",
                  "action": "upload"
                }
                """;

        Request postRequest = new Request.Builder()
                .url("https://httpbin.org/post")
                .post(RequestBody.create(jsonBody, JSON))
                .build();

        try (Response response = client.newCall(postRequest).execute()) {
            System.out.println("POST 状态码: " + response.code());
            System.out.println("返回内容: " + response.body().string());
        }

        // ================================
        // 3️⃣ 下载文件并保存到本地
        // ================================
        String fileUrl = "https://httpbin.org/image/png";
        Request getFile = new Request.Builder().url(fileUrl).build();

        try (Response response = client.newCall(getFile).execute()) {
            if (!response.isSuccessful()) throw new IOException("下载失败: " + response);
            byte[] bytes = response.body().bytes();
            Files.write(Path.of("download.png"), bytes);
            System.out.println("✅ 文件已保存到 download.png");
        }

        // ================================
        // 4️⃣ 异步请求（非阻塞）
        // ================================
        Request asyncRequest = new Request.Builder()
                .url("https://httpbin.org/get")
                .build();

        client.newCall(asyncRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                System.err.println("❌ 异步请求失败: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                System.out.println("✅ 异步响应状态码: " + response.code());
                System.out.println("响应内容: " + response.body().string());
            }
        });

        // 为了让异步请求有时间完成
        Thread.sleep(3000);
    }
}
