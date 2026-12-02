package com.takahome.server.p35parser.meili

import com.meilisearch.sdk.Client
import com.meilisearch.sdk.model.TaskInfo



fun TaskInfo.waitTaskFinished(client: Client? = null) {
    (client ?: app_meili_search_service.client)
        .waitForTask(this.taskUid, Client.timeoutInMs_30m)
}


/*

meilisearch希望获取某个index下的所有文档的id 如何获取？

 */