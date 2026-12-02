package com.takahome.server.p33download.etc.etc3;

import com.fasterxml.jackson.dataformat.toml.TomlMapper;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class JacksonTomlExample {
    public static void main(String[] args) throws IOException {
        TomlMapper mapper = new TomlMapper();

        Map<String, Object> config = new LinkedHashMap<>();
        Map<String, Object> section = new LinkedHashMap<>();
        
        // 包含真实 \n 的多行文本
        String multiLineText = "Line 1: Java TOML\nLine 2: Multi-line string\nLine 3: True formatting";
        
        section.put("description", multiLineText);
        config.put("app", section);

        // 写入文件
        mapper.writeValue(new File("demoxxxx.toml"), config);
    }
}