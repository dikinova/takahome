# cd ../base; bash ./restart.sh

set -e

bash ./down.sh

cp ../database.env ./database.env

#podman无法支持将env-file指向父目录之中的文件。只能手动拷贝到当前目录然后执行。
sudo podman compose \
  --project-directory . \
  --env-file ./database.env \
  -f pgsql/compose.yml \
  -f redis/compose.yml \
  -f solr/compose.yml \
  up -d

sleep 10s

if (( 1 == 0 )); then

  #这样其实是有问题的 因为会有历史数据的存留 是否会干扰呢？ todo
  #bash ./init-services.sh
#  fish ./init-services.fish

fi


sleep 3s

#删除之 防止增加维护困难。
rm -rf ./database.env


echo restart all ok










