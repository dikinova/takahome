set -e

if [ -f "../database.env" ]; then
    cp ../database.env ./database.env
else
    echo "step71075 ../database.env not exist"
fi
#cp ../database.env ./database.env

set -a
source database.env
set +a

#sudo() {
#    command sudo -E "$@"
#}

echo PWD:$PWD

# 因为podman-compose暂时不支持 project-directory的参数 需要将compose中的env相对路径改成相对compose文件的数值。
#  --project-directory . \
sudo /usr/local/bin/podman-compose --env-file ./database.env \
  -f pgsql/compose.yml \
  -f redis/compose.yml \
  -f solr/compose.yml \
  down --remove-orphans

sleep 3s

#删除之 防止增加维护困难。
rm -rf ./database.env

