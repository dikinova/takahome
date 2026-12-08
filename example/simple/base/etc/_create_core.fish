echo "step32538 create core begin"

#如下的管道写法会丢失curl的退出状态。
# set result (curl -fsS "$solr_cores" | string collect)
# or exit 4

set response (curl -fsSL "$solr_cores")
or exit 8
set result (string collect $response)

if not str_contains "$result" "$solrCore"
#     curl "$solr/admin/cores?action=CREATE&name=taka_video&instanceDir=taka_video&configSet=_default"
#     set solr http://localhost:5434/solr
    set response (curl -fsSL "$solrUrl/admin/cores?action=CREATE&name=$solrCore&instanceDir=$solrCore&configSet=_default")
    or exit 15
    set result (string collect $response)
    #注意变量的传递 一定用双引号。否则可能被空格分割成多个变量。
    if not str_contains "$result" '"status":0'
        echo "err95237 status bad"
        echo "$result" | head -111
        exit 11
    end
    echo "step33674 create core ok"

end

set response (curl -fsSL "$solr_cores" )
or exit 18
set result (string collect $response)

if not str_contains "$result" "taka_video"
    echo "err18245 core bad"
    echo "$result" | head -111
    exit 22
end

echo "step32538 create core end"