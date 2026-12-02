
# rm -rf .idea

echo step11450

rm -rf .gradle
rm -rf build

echo step11451


#这样写在fish中不能正常运行
# rm -rf */build

# 也就是说，dirs 里存的是当前目录下每个一级子目录里的 build 文件夹路径。
# ; 只是分隔两条命令
# and 是 fish 的条件连接符：只有前一条命令成功（退出码为 0）才执行后面的命令
set -l dirs */build; and rm -rf $dirs

echo step11452

./gradlew clean

echo step11453




#rm -rf iosApp/iosApp.xcworkspace
#rm -rf iosApp/iosApp.xcodeproj/project.xcworkspace
#rm -rf iosApp/iosApp.xcodeproj/xcuserdata