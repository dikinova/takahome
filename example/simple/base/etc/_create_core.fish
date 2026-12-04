echo "step32538 create core begin"

set result (curl -fsS "$solr_cores" | string collect)
or exit 4

if not str_contains "$result" "$solrCore"
#     curl "$solr/admin/cores?action=CREATE&name=taka_video&instanceDir=taka_video&configSet=_default"
#     set solr http://localhost:5434/solr
    set result (curl -fsS "$solrUrl/admin/cores?action=CREATE&name=$solrCore&instanceDir=$solrCore&configSet=_default" | string collect)
    if not str_contains $result '"status":0'
        exit 112
    end
    echo "step33674 create core ok"

end

set result (curl -fsS "$solr_cores" | string collect)
or exit 18

if not str_contains "$result" "taka_video"
    echo "$result" | head -111
    exit 22
end


echo "step32538 create core end"