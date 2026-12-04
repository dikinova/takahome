

echo "step85739 update schema begin"

#config
curl -X POST \
    -H 'Content-Type: application/json' \
    -d '{
        "set-user-property": {
          "update.autoCreateFields": "false"
        }
    }' \
    $solrUrl/$solrCore/config

or exit 11

set solrSchema (cat ./solr/schema.json | string collect)
or exit 18

#schema
curl -X POST \
    -H 'Content-Type: application/json' \
    -d "$solrSchema" \
    $solrUrl/$solrCore/schema
#     http://localhost:8983/solr/video/schema
or exit 23


set result (curl -s "$solrUrl/$solrCore/schema?wt=json" | string collect)
or exit 28
if not str_contains $result "chanid"
    echo $result
    exit 32
end


echo "step85739 update schema end"


