package com.takahome.server.p33download.etc;

import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.hocon.HoconConfigurationLoader;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.io.File;
import java.io.IOException;

public class HoconExample {

    @ConfigSerializable
    public static class AppConfigPojo {
        public String title = "My Document";
        public String script = "SELECT * FROM users\nWHERE status = 'ACTIVE'\nORDER BY id DESC;";
    }

    public static void main(String[] args) throws IOException {
        AppConfigPojo appConfig = new AppConfigPojo();
        File file = new File("demoxx.tmp");

        // 1. 创建基于文件的 HOCON 加载器
        HoconConfigurationLoader loader = HoconConfigurationLoader.builder()
                .file(file)
                .build();

        // 2. 将 POJO 直接写入配置节点
        CommentedConfigurationNode node = loader.createNode();
        node.set(AppConfigPojo.class, appConfig);

        // 3. 保存到文件（会自动渲染为物理多行 """ 格式）
        loader.save(node);

        // 如果需要控制台打印，可以直接读取写入后的文本
        System.out.println(org.apache.commons.io.FileUtils.readFileToString(file, "UTF-8"));
    }
}