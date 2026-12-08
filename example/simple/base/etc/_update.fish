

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

set response (cat ./solr/schema.json)
or exit 18
set solrSchema (string collect $response)

#schema
curl -X POST \
    -H 'Content-Type: application/json' \
    -d "$solrSchema" \
    $solrUrl/$solrCore/schema
#     http://localhost:8983/solr/video/schema
or exit 23


set response (curl -s "$solrUrl/$solrCore/schema?wt=json")
or exit 28
set result (string collect $response)
if not str_contains "$result" "chanid"
    echo $result
    exit 32
end


echo "step85739 update schema end"


