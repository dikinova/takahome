package com.dkn.jvm.ccommon.learn_java;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BCryptPasswordGenerator {

    public static void main(String[] args) {
        // 创建编码器，强度可以设置为 10 到 31 之间. ruoyi网站使用的10参数。
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);

        String rawPassword = "harry20250929";
        // 生成加密后的密码
        String encodedPassword = encoder.encode(rawPassword);

        System.out.println(encodedPassword);
        // 输出示例： {bcrypt}$2a$12$dXJ3SW6G7P.XBLBvanJYv.O09dG2WJ.9sS7sDPB.7A7V1b0aU2nKq

        // 验证密码（检查明文密码是否与加密密码匹配）
        boolean isMatch = encoder.matches(rawPassword, encodedPassword);
        System.out.println("Password matches: " + isMatch); // 输出： true
    }
}