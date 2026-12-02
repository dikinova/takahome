set -e

# 1. 开启自动导出属性
set -a

# 2. 加载同目录下的 .env 文件
#source "$(dirname "$0")/.env"
# 或者更简单的写法（如果脚本就在当前目录执行）：
source ../database.env

# 3. 关闭自动导出属性（避免影响脚本后续逻辑）
set +a


SolrName="${PROJNAME}-solr"
echo init solr config
sudo docker exec $SolrName mkdir -p /var/solr/data/configsets
#这是docker容器内的目录拷贝
sudo docker exec $SolrName cp -a \
/opt/solr/server/solr/configsets/_default \
/var/solr/data/configsets/

curl -s http://localhost:${SOLR_SERVER_PORT}/solr/admin/info/system | head


echo init solr all ok






