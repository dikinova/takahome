
cd ..

# 拷贝 common kt代码到本地目录
cd ../takahome
rm -rf ./zkts/shared/src/commonMain/kotlin/com/*
cp -r ./src/main/common/* ./zkts/shared/src/commonMain/kotlin/

# 对kt代码中的JsExport等注解进行处理
cd ./zkts
python3 python/cp_kt_files.py ./shared/src/commonMain/kotlin


# exit

# 有时候kotlin编译会出现内部文件版本不一致bug。 > Task :kotlinStoreYarnLock FAILED
# 编译一次 需要3分钟？ kotlinNpmInstall 运行非常缓慢！
# rm -rf kotlin-js-store
# rm -rf build/js


rm -rf shared/build
rm -rf .gradle


# ----------------------------

./gradlew clean

./gradlew :shared:jsBrowserProductionLibraryDistribution --info


# cp ./build/js/packages/zkts-shared/kotlin/* ./web/src/kotlin/

#复制js build产物到其他目录 看是否能解决module过段时间就自动丢失的问题？
mkdir -p ./etc/zkts-shared
cp -r ./build/js/packages/zkts-shared/* ./etc/zkts-shared/

cd my-player
npm install ../etc/zkts-shared
cd ..

# cd web
# npm install ../build/js/packages/zkts-shared
# cd ..




