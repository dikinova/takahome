#!/usr/bin/env fish

# 遇到錯誤時退出
# set -e

sleep 10s

#
function str_contains
#函数直接返回 string match 的退出状态码：
# - 0：匹配成功（true）。
# - 1：没有匹配（false）。
    string match -q "*$argv[2]*" -- "$argv[1]"
end

if str_contains "abc" "x"
    exit 1
end
if not str_contains "abc" "a"
    exit 1
end

# 1. 加載同目錄下的 database.env
# source ../database.env

#这是处理简单env文件的方法。不能嵌套解析。只是最简单替换。
while read -l line
    # 跳過空行和註釋
    string match -qr '^\s*(#|$)' -- "$line"; and continue

    set -l parts (string split -m 1 '=' -- "$line")
    set -gx $parts[1] (string trim -c '"' -- "$parts[2]")
end < ../database.env

# 2. 設置 Solr 容器名稱
set SolrName "$TKH_BASE_PROJ-solr"

# 5. 設置 Solr API 地址
set solrUrl "http://localhost:$SOLR_SERVER_PORT/solr"
# set solrUrl "$solr"
set solrCore "taka_video"
set solr_info "$solrUrl/admin/info/system"
set solr_cores "$solrUrl/admin/cores?action=STATUS&wt=json"

echo "step11063 init solr config"

if true

    # 3. 創建 configsets 目錄
    sudo podman exec "$SolrName" \
        mkdir -p /var/solr/data/configsets
    or exit 50

    # 4. 複製默認 ConfigSet
    # 這是容器內部的目錄拷貝，不是創建 Core 的動作。
    sudo podman exec "$SolrName" \
        cp -a \
        /opt/solr/server/solr/configsets/_default \
        /var/solr/data/configsets/
    or exit 58

    #判断conf目录是否正常存在 应该有某些配置文件存在
    set result (sudo podman exec $SolrName ls -lha /var/solr/data/configsets/_default/conf | string collect)
    or exit 62
    if not str_contains "$result" '*stopwords.txt*'
        echo "$result" | head -111
        exit 92
    end

end

sleep 3s

if true

    # 6. 查看 Solr 系統信息
    echo "step27540 cmd: curl -s $solr_info"
    curl -s "$solr_info" | head -222
    set response (curl -fsS "$solr_info")
    or exit 78
    echo

    # 7. 查看 Solr Core 信息
    echo "step45480 cmd: curl -s $solr_cores"
    curl -s "$solr_cores" | head -222
    set response (curl -fsS "$solr_cores")
    or exit 88
    echo

end

if true

    source ./etc/_create_core.fish
    or exit 91

end

if true

    source ./etc/_update.fish
    or exit 98

end


#todo 应该有更明确和严格的校验solr初始化的手段？如果初始化失败 在安装脚本中是否后反映出来？

echo "step66863 init-services end"


function _comment_


# 有一個問題：or 檢查的是整個 pipeline 的退出碼，而 pipeline 通常返回最後一個命令 head 的退出碼。
# curl -s "$solr_info" | head -222
# or exit 1



end

