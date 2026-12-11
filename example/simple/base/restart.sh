# cd ../base; bash ./restart.sh

set -euo pipefail


#这个down-sh会删除env文件。所以只能放在第一行执行。
bash ./down.sh

#if [ -f "../database.env" ]; then
#    cp ../database.env ./database.env
#else
#    echo "step71075 ../database.env not exist"
#fi
cp ../database.env ./database.env

set -a
source database.env
set +a

#sudo() {
#    command sudo -E "$@"
#}

echo PWD:$PWD

#podman无法支持将env-file指向父目录之中的文件。只能手动拷贝到当前目录然后执行。
#  --project-directory . \
#sudo -E
sudo /usr/local/bin/podman-compose \
  --env-file ./database.env \
  -f pgsql/compose.yml \
  -f redis/compose.yml \
  -f solr/compose.yml \
  up -d

sleep 1s

if (( 1 == 0 )); then

  #这样其实是有问题的 因为会有历史数据的存留 是否会干扰呢？ todo
  #bash ./init-services.sh
  #  fish ./init-services.fish
  echo init run

fi


sleep 5s

#删除之 防止增加维护困难。
rm -rf ./database.env


echo restart all ok










