function __doc

运行
cd ../takahome
fish ./installer/install-run-demo.fish

sudo apt install kotlin


end


#提前sudo 避免后续脚本中执行sudo输入密码 最好将sudo的时间设置更长一些。
# Ubuntu 中，sudo 默认的认证有效时间通常是 15 分钟。
sudo -v

if false

    rm -f ./zetc/install.jar
    kotlinc $(find ./src/main/java/com/takahome/install -name "*.kt") -include-runtime -d ./zetc/install.jar
    or exit 19
    # 保存jar在zetc目录 避免加入git。
    # kotlinc src/main/java/install.kt -include-runtime -d ./zetc/install.jar
    ls ./zetc/*.jar -lh

end

if true

rm -f ./installer/installer.jar &&\
./gradlew :installer:shadowJar &&\
    cp -f ./installer/build/libs/installer-all.jar ./installer/installer.jar
or exit 33

end


echo start install.jar demo

echo 停止和删除所有 名称dkse开头的容器
sudo podman rm -f (sudo podman ps -aq --filter "name=^dksedb")
sudo podman rm -f (sudo podman ps -aq --filter "name=^dkse")
# 打印 Error: you must provide at least one name or id。 是否应该提前stop 然后rm？

# sudo podman volume ls
# DRIVER      VOLUME NAME
# local       dksedb_pgsql-data
# local       dksedb_redis-data/
# local       dksedb_solr-data
echo 删除所有database使用volumes
sudo podman volume ls -q | grep '^dksedb' | xargs -r sudo podman volume rm

# java -jar zetc/installer.jar simple
echo start install.jar
sudo -v && java -jar ./installer/installer.jar simple demo



function __append









end
