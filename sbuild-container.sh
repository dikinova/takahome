#!/bin/bash
set -e

#rm -f out*.tmp
#rm -f tmp/tmp*

#fish tetc/check_home_lan.fish

echo step26539

if (( 1 == 1 )); then

  sudo rm -rf out*.tmp || true

  sudo rm -rf tmp/tmp* || true

  sudo rm -rf ./installer/build/* || true

  sudo rm -rf ./build/* || true

  ./gradlew clean

fi


#source tetc/java_version.sh

# 设置 JAVA_HOME 为 JDK 17
# 确保 PATH 也更新
#export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
#export PATH=$JAVA_HOME/bin:$PATH

echo step95094

#这是防止发生锁的冲突。因为gradle目录会共享给容器中使用。多个gradle进程会导致冲突。
./gradlew --stop

rm ./build/compose/* -rf || true

#./gradlew build --info

#原来是安装jdk进行编译。后来发现fedora44不再有jdk21只能安装jdk25 于是在编译上导致兼容问题。
# 干脆使用容器来进行编译来避免版本问题。
#这里不要使用sudo 这个仅仅是编译 用完就删除容器。gradle使用的三方类库jar会在特定目录之中保存下来。
podman run --rm -it \
    --userns=keep-id \
    -e HOME=/home/builder \
    -e GRADLE_USER_HOME=/home/builder/.gradle \
    -v "$PWD:/workspace:Z" \
    -v "$HOME/.gradle:/home/builder/.gradle:Z" \
    -w /workspace \
    docker.io/library/eclipse-temurin:21-jdk \
    ./gradlew clean build createDistributable --info

#sudo -E podman run --rm -it \
#    -v "$PWD:/workspace:Z" \
#    -w /workspace \
#    docker.io/library/eclipse-temurin:21-jdk \
#    ./gradlew build createDistributable --info

#./gradlew build createDistributable --info

date