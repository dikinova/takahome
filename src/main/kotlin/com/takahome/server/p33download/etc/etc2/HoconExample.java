package com.takahome.server.p33download.etc.etc2;

import org.apache.commons.io.FileUtils;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.hocon.HoconConfigurationLoader;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class HoconExample {

    @ConfigSerializable
    public static class AppConfigPojo {
        public String title = "My Document";
        // 带有真实 \n 的多行文本
        public String script = "SELECT * FROM users\nWHERE status = 'ACTIVE'\nORDER BY id DESC;";
    }

    public static void main(String[] args) throws IOException {
        AppConfigPojo appConfig = new AppConfigPojo();
        File file = new File("demoxx.tmp");

        // 核心修改：明确配置 Loader 的输出样式选项
        HoconConfigurationLoader loader = HoconConfigurationLoader.builder()
                .file(file)
//                .emitOutputFormatted(true) // 开启美化格式输出
                .build();

        CommentedConfigurationNode node = loader.createNode();
        node.set(AppConfigPojo.class, appConfig);

        // 保存文件
        loader.save(node);

        // 控制台查看文件内容
        System.out.println(FileUtils.readFileToString(file, StandardCharsets.UTF_8));
    }
}