package com.dkn.jvm.ccommon.learn_java;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.util.StreamUtils;

import java.nio.charset.StandardCharsets;

public class SpringResourceLoader {

    public static void main(String[] args) throws Exception {
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

        // 使用 "classpath*:" 前缀来搜索所有类路径下
        // 使用 "*.txt" 匹配所有 txt 文件
        Resource[] resources = resolver.getResources("classpath*:config/*.txt");

        for (Resource resource : resources) {
            System.out.println("找到资源: " + resource.getFilename());
            System.out.println("URL: " + resource.getURL());

            // 读取资源内容
            if (resource.isReadable()) {
                String content = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
                System.out.println("内容: " + content);
            }
            System.out.println("------");
        }
    }
}