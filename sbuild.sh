#!/bin/bash
set -e

rm -f out*.tmp || true

rm -f tmp/tmp* || true

fish ./tetc/check_home_lan.fish

echo step26539


#source ./tetc/java_version.sh

#./gradlew --stop

fish ./tetc/cleanup.fish

./gradlew printKotlinVersion

./gradlew --version

echo step32813




# 设置 JAVA_HOME 为 JDK 17
# 确保 PATH 也更新
#export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
#export PATH=$JAVA_HOME/bin:$PATH

echo step95094


./gradlew clean build createDistributable --info

date