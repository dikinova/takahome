//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package com.meilisearch.sdk;

import com.meilisearch.sdk.json.GsonJsonHandler;
import com.meilisearch.sdk.json.JsonHandler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
//import lombok.Generated;

public class Config {
    protected final String hostUrl;
    protected final String apiKey;
    public  HttpClient httpClient;
    protected final Map<String, String> headers;
    protected JsonHandler jsonHandler;

    public Config(String hostUrl) {
        this(hostUrl, "");
    }

    public Config(String hostUrl, String apiKey) {
        this(hostUrl, apiKey, new GsonJsonHandler(), new String[0]);
    }

    public Config(String hostUrl, String apiKey, JsonHandler jsonHandler) {
        this(hostUrl, apiKey, jsonHandler, new String[0]);
    }

    public Config(String hostUrl, String apiKey, String[] clientAgents) {
        this(hostUrl, apiKey, new GsonJsonHandler(), clientAgents);
    }

    public Config(String hostUrl, String apiKey, JsonHandler jsonHandler, String[] clientAgents) {
        this.hostUrl = hostUrl;
        this.apiKey = apiKey;
        this.headers = this.configHeaders(clientAgents);
        this.jsonHandler = jsonHandler;
        this.httpClient = new HttpClient(this);
    }

    public String getBearerApiKey() {
        return "Bearer " + this.apiKey;
    }

    private Map<String, String> configHeaders(String[] clientAgents) {
        List<String> list = new ArrayList(Arrays.asList(clientAgents));
        list.add(0, Version.getQualifiedVersion());
        Map<String, String> data = new HashMap();
        data.put("User-Agent", String.join(";", list));
        return data;
    }

//    @Generated
    public String getHostUrl() {
        return this.hostUrl;
    }

//    @Generated
    public String getApiKey() {
        return this.apiKey;
    }

//    @Generated
    public HttpClient getHttpClient() {
        return this.httpClient;
    }

//    @Generated
    public Map<String, String> getHeaders() {
        return this.headers;
    }

//    @Generated
    public JsonHandler getJsonHandler() {
        return this.jsonHandler;
    }

//    @Generated
    public void setJsonHandler(JsonHandler jsonHandler) {
        this.jsonHandler = jsonHandler;
    }
}
