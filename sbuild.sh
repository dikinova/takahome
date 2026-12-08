#!/bin/bash
set -e

if (( 1 == 1 )); then

  sudo rm -rf out*.tmp || true

  sudo rm -rf tmp/tmp* || true

  sudo rm -rf ./installer/build/* || true

  sudo rm -rf ./build/* || true

#  fish ./tetc/cleanup.fish

  ./gradlew clean


fi

fish ./tetc/check_home_lan.fish

echo step26539

#source ./tetc/java_version.sh

#./gradlew --stop





./gradlew printKotlinVersion

./gradlew --version

echo step32813




# 设置 JAVA_HOME 为 JDK 17
# 确保 PATH 也更新
#export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
#export PATH=$JAVA_HOME/bin:$PATH

echo step95094


./gradlew build createDistributable --info

date