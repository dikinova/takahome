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

sudo podman exec "$SolrName" \
    mkdir -p /var/solr/data/configsets

# 這是容器內部的目錄拷貝 这不是创建core的动作。
sudo podman exec "$SolrName" \
    cp -a \
    /opt/solr/server/solr/configsets/_default \
    /var/solr/data/configsets/

solr_info=http://localhost:${SOLR_SERVER_PORT}/solr/admin/info/system
solr_cores="http://localhost:${SOLR_SERVER_PORT}/solr/admin/cores?action=STATUS&wt=json"








echo cmd: curl -s $solr_info
curl -s $solr_info | head -222

echo cmd: curl -s $solr_cores
curl -s $solr_cores | head -222

echo init solr all ok






