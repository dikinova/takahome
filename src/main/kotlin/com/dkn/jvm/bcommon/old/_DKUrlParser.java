package com.dkn.jvm.bcommon.old;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class _DKUrlParser {
    public static Map<String, String> parseQueryParams(String query) {
        assert query != null;
        if (query == null || query.isEmpty()) {
            return Map.of();
        }

        return Arrays.stream(query.split("&"))
                .map(param -> param.split("=", 2))
                .collect(Collectors.toMap(
                        arr -> decode(arr[0]),
                        arr -> arr.length > 1 ? decode(arr[1]) : "",
                        (existing, replacement) -> replacement // 处理重复key的情况
                ));
    }

    private static String decode(String encoded) {
        return URLDecoder.decode(encoded, StandardCharsets.UTF_8);
    }
}