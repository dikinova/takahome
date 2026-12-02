


一般情況下，docker compose down 不會刪除 volume 中的數據。

如下命令会删除volume中的数据
docker compose down --volumes


#### solr初始化

SolrName=dkn-solr-1
echo init solr config
sudo docker exec $SolrName mkdir -p /var/solr/data/configsets
#这是docker容器内的目录拷贝
sudo docker exec $SolrName cp -a \
/opt/solr/server/solr/configsets/_default \
/var/solr/data/configsets/
echo init solr all ok

    todo
    如何在代码中判断solr是否完成初始化？









#### solr core查看


查看所有core
curl -s 'http://localhost:5434/solr/admin/cores?action=STATUS&wt=json'

    新建的solr 没有任何core信息
    {
    "responseHeader":{
    "status":0,
    "QTime":0
    },
    "initFailures":{ },
    "status":{ }
    }

curl -s 'http://localhost:5434/solr/admin/cores?action=STATUS&wt=json'

    简单验证的话 存在 "$coreName": 这样的结构

    {
    "responseHeader":{
    "status":0,
    "QTime":28
    },
    "initFailures":{ },
    "status":{
    "taka_video":{
    "name":"taka_video",
    "instanceDir":"/var/solr/data/taka_video",
    "dataDir":"/var/solr/data/taka_video/data/",
    "config":"solrconfig.xml",
    "schema":"managed-schema.xml",
    "startTime":"2026-11-23T05:31:16.752Z",
    "uptime":514981593,
    "index":{
    "numDocs":87533,
    "maxDoc":89191,
    "deletedDocs":1658,
    "version":3350,
    "segmentCount":17,
    "current":true,
    "hasDeletions":true,
    "directory":"org.apache.lucene.store.NRTCachingDirectory:NRTCachingDirectory(MMapDirectory@/var/solr/data/taka_video/data/index lockFactory=org.apache.lucene.store.NativeFSLockFactory@3b18d3ca; maxCacheMB=48.0 maxMergeSizeMB=4.0)",
    "segmentsFile":"segments_il",
    "segmentsFileSizeInBytes":1565,
    "userData":{
    "commitTimeMSec":"1795925414774",
    "commitCommandVer":"1883164287722061824"
    },
    "lastModified":"2026-11-29T04:10:14.774Z",
    "sizeInBytes":282041689,
    "size":"268.98 MB"
    }
    }
    }
    }


### pgssql


#### pgsql导出schema

pg_dump \
-h 192.168.0.142 \
-p 5432 \
-U takahome \
-d takahome_app_prod \
--schema-only \
--no-owner \
--no-privileges \
-f pgsql/pgsql_schema.sql

    todo
    如何在代码中所判断pgsql是否完成初始化？




