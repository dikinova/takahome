package com.takahome.server.p35parser.meili.etc;

import com.dkn.jvm.dcommon.AT3;
import com.meilisearch.sdk.Client;
import com.meilisearch.sdk.Config;
import com.meilisearch.sdk.Index;
import com.meilisearch.sdk.model.DocumentsQuery;
import com.meilisearch.sdk.model.Results;
import com.takahome.server.p35parser.meili.MyMeiliCtt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MeilisearchIdFetcher2 {

    // 替换为你的 Meilisearch 服务地址和 API Key
    private static final String MEILI_HOST = MyMeiliCtt.INSTANCE.getMeili_host_url();// "http://localhost:7700";
    private static final String API_KEY = MyMeiliCtt.INSTANCE.getMeili_host_apikey();// "YOUR_MASTER_OR_ADMIN_KEY";
    private static final String INDEX_UID = "ytb-video"; // 替换为你的 Index 名称

    public static void main(String[] args) {
        try {
            // 1. 初始化 Meilisearch 客户端
            Config config = new Config(MEILI_HOST, API_KEY);
            Client client = new Client(config);
            Index index = client.index(INDEX_UID);

            // 2. 拉取所有 ID
            List<String> allIds = getAllDocumentIds(index);

            // 3. 打印结果
            System.out.println("----------------------------------------");
            System.out.println("成功拉取到的 ID 总数量: " + allIds.size());
            System.out.println("前 10 个 ID 示例: " + allIds.subList(0, Math.min(10, allIds.size())));
            System.out.println("----------------------------------------");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 分页遍历获取指定 Index 下的所有文档 ID
     */
    public static List<String> getAllDocumentIds(Index index) throws Exception {
        List<String> allIds = new ArrayList<>();

        int offset = 0;
        int limit = 1000; // 每页拉取 1000 条（建议值：500 ~ 1000）
        boolean hasMore = true;

        while (hasMore) {
            // 配置文档查询参数：仅返回 id 字段，提升传输速度并节省内存
            DocumentsQuery query = new DocumentsQuery()
                    .setOffset(offset)
                    .setLimit(limit)
                    .setFields(new String[]{"id"}); // 关键点：只拉取 id 字段

            // 执行请求（返回类型为 HashMap 的列表）
            Results<HashMap> results = index.getDocuments(query, HashMap.class);
            Object[] rawDocuments = results.getResults();

            if (rawDocuments != null) {
                for (Object doc : rawDocuments) {
                    if (doc instanceof Map) {
                        Map<?, ?> map = (Map<?, ?>) doc;
                        Object idObj = map.get("id");
                        if (idObj != null) {
                            allIds.add(idObj.toString());
                        }
                    } else {
                        // 兼容防守：万一它被转成了某些特殊对象，尝试反射获取 getId() 或直接转 String
                        System.err.println("【Warning】未预测的元素类型: " + doc.getClass().getName());
                        // 打印出 doc 到底是个什么类，以及它的 ClassLoader
                        System.err.println("【DEBUG】doc 的实际类型是: " + doc.getClass().getName());
                        System.err.println("【DEBUG】doc 的 ClassLoader 是: " + doc.getClass().getClassLoader());
                        System.err.println("【DEBUG】HashMap 的 ClassLoader 是: " + HashMap.class.getClassLoader());

                        AT3.Companion.never("err21249");
                    }
                }
            }

//            Results<DocumentIdDTO> results = index.getDocuments(query, DocumentIdDTO.class);
//            Object[] documents = results.getResults();
            /*
            上面一行出错
            java.lang.ClassCastException: class [Ljava.lang.Object; cannot be cast to class [Lcom.takahome.p35parser.meili.etc.DocumentIdDTO; ([Ljava.lang.Object; is in module java.base of loader 'bootstrap'; [Lcom.takahome.p35parser.meili.etc.DocumentIdDTO; is in unnamed module of loader 'app')

             */


            if (rawDocuments == null || rawDocuments.length == 0) {
                break;
            }

//            // 提取每条文档的 id 并加入结果集
//            for (Object doc : documents) {
//                if (doc instanceof DocumentIdDTO) {
//                    DocumentIdDTO doc2 = (DocumentIdDTO) doc;
//                    Object idObj = doc2.getId();
//                    if (idObj != null) {
//                        allIds.add(idObj.toString());
//                    }
//                } else {
//                    // 打印出 doc 到底是个什么类，以及它的 ClassLoader
//                    System.err.println("【DEBUG】doc 的实际类型是: " + doc.getClass().getName());
//                    System.err.println("【DEBUG】doc 的 ClassLoader 是: " + doc.getClass().getClassLoader());
//                    System.err.println("【DEBUG】DocumentIdDTO 的 ClassLoader 是: " + DocumentIdDTO.class.getClassLoader());
//
//                    AT3.Companion.never("err42197");
//                }
//
//            }

            // 判断是否还有下一页
            if (rawDocuments.length < limit) {
                hasMore = false; // 返回数量小于 limit，说明已拉取到最后一页
            } else {
                offset += limit;  // 累加偏移量，准备拉取下一页
            }
        }

        return allIds;
    }
}