package com.takahome.server.p33download.etc.etc3;

import com.fasterxml.jackson.dataformat.toml.TomlMapper;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
//import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;

public class TomlExample {
    public static class AppConfigPojo {
        public String title = "My Document";
        public String script = "SELECT * FROM users\nWHERE status = 'ACTIVE'\nORDER BY id DESC;";
    }

    public static void main(String[] args) throws IOException {
        AppConfigPojo appConfig = new AppConfigPojo();
        
        TomlMapper mapper = new TomlMapper();
        String tomlString = mapper.writeValueAsString(appConfig);

        File f = new File("demoxx.toml");
        FileUtils.writeStringToFile(f, tomlString, StandardCharsets.UTF_8);

        System.out.println(tomlString);
    }


//    import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;








}










