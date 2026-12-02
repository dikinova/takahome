set -e

cp ../database.env ./database.env

sudo podman compose --env-file ./database.env \
  --project-directory . \
  -f pgsql/compose.yml \
  -f redis/compose.yml \
  -f solr/compose.yml \
  down --remove-orphans --volumes

sleep 3s

#删除之 防止增加维护困难。
rm -rf ./database.env


