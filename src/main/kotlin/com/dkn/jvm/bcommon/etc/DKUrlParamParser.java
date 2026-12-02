package com.dkn.jvm.bcommon.etc;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class DKUrlParamParser {
    
    /**
     * 解析URL参数字符串为Map
     * @param query 参数字符串（如：name=john&age=25）
     * @return 参数Map
     */
    public static Map<String, String> parseQueryString(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.trim().isEmpty()) {
            return params;
        }
        
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length > 0) {
                String key = decode(keyValue[0]);
                String value = keyValue.length > 1 ? decode(keyValue[1]) : "";
                params.put(key, value);
            }
        }
        return params;
    }
    
    /**
     * 从完整URL中解析参数
     * @param url 完整URL
     * @return 参数Map
     */
    public static Map<String, String> parseUrl(String url) {
        if (url == null) {
            return new HashMap<>();
        }
        
        int queryIndex = url.indexOf('?');
        if (queryIndex == -1 || queryIndex == url.length() - 1) {
            return new HashMap<>();
        }
        
        String queryString = url.substring(queryIndex + 1);
        // 处理可能的fragment部分
        int fragmentIndex = queryString.indexOf('#');
        if (fragmentIndex != -1) {
            queryString = queryString.substring(0, fragmentIndex);
        }
        
        return parseQueryString(queryString);
    }
    
    private static String decode(String encoded) {
        return URLDecoder.decode(encoded, StandardCharsets.UTF_8);
    }
    
    /**
     * 测试示例
     */
    public static void main(String[] args) {
        String url = "https://example.com/path?name=John+Doe&age=25&city=New+York";
        Map<String, String> params = parseUrl(url);
        
        params.forEach((key, value) -> 
            System.out.println(key + " = " + value));
        // 输出：
        // name = John Doe
        // age = 25
        // city = New York
    }

}