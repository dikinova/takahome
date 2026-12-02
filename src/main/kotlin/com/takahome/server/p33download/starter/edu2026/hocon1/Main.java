package com.takahome.server.p33download.starter.edu2026.hocon1;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import com.typesafe.config.ConfigObject;
import com.typesafe.config.ConfigValue;

import java.io.File;
import java.util.Map;

public class Main {
    public static void main(String[] args) {

        Main_testKt.writefile();

        Config config = ConfigFactory.parseFile(
                new File("/tmp/testa.txt")
        );

        ConfigObject plugins = config.getObject("plugins");

//        plugins.forEach((k,v)=>{});

        plugins.forEach((k, v) -> {
            String pluginName = k;// entry.getKey();

            Config pluginConfig = ((ConfigObject) v)
                    .toConfig();

            String type = pluginConfig.getString("type");
            boolean enabled = pluginConfig.getBoolean("enabled");

            System.out.println("插件名称: " + pluginName);
            System.out.println("类型: " + type);
            System.out.println("启用: " + enabled);

            Config options = pluginConfig.getConfig("options");

            for (Map.Entry<String, ConfigValue> option
                    : options.root().entrySet()) {
                System.out.println(
                        "  " + option.getKey() + " = "
                                + option.getValue().unwrapped()
                );
            }

        });

        if (false)
            for (Map.Entry<String, ConfigValue> entry : plugins.entrySet()) {
                String pluginName = entry.getKey();

                Config pluginConfig = ((ConfigObject) entry.getValue())
                        .toConfig();

                String type = pluginConfig.getString("type");
                boolean enabled = pluginConfig.getBoolean("enabled");

                System.out.println("插件名称: " + pluginName);
                System.out.println("类型: " + type);
                System.out.println("启用: " + enabled);

                Config options = pluginConfig.getConfig("options");

                for (Map.Entry<String, ConfigValue> option
                        : options.root().entrySet()) {
                    System.out.println(
                            "  " + option.getKey() + " = "
                                    + option.getValue().unwrapped()
                    );
                }
            }
    }
}