function __doc

    在本地开发设备上运行。或者ssh terminal, tmux上运行均可。

    cd ../takahome && fish docker-build.fish

end

#打开脚本开关 错误则退出脚本
# status on-error


export LANG=C.UTF-8
export LC_ALL=C.UTF-8

# build docker_base image
sudo docker build \
    --network=host \
    --file Docker.base.dockerfile \
    -t takahome_base:latest \
    . 2>&1

or exit 20

# 提取 appversion 并导出为环境变量
export APPVERSION=$(find ./src -type f -name "APPTITLE.kt" | xargs cat  | grep VERSION | grep -o '"[^"]*"' | tr -d '"')
echo takahome version: $APPVERSION

if true
    bash ./sbuild.sh
end

if false
    bash ./sbuild-cache.sh
end

if false
    ./gradlew --stop

    fish ./tetc/cleanup.fish

    echo "checkRuntime --info"
    ./gradlew checkRuntime --info

    # 1. 清理并构建
    ./gradlew clean
    ./gradlew createDistributable

end



# 2. 检查构建产物
echo "=== check build files ==="

echo list build/distributions/
ls -la build/distributions/ 2>/dev/null || echo "build/distributions/ not exist"
echo list build/libs/
ls -la build/libs/ 2>/dev/null || echo "build/libs/ not exist"

# 3. 查看 Docker 构建上下文
echo "=== Docker print ==="
ls -la | grep -E "(build|dist|target|lib)"

# 4. 检查 .dockerignore
echo "=== .dockerignore .dockerignore file ctt ==="
cat .dockerignore 2>/dev/null || echo ".dockerignore not exist"

#本地文件拷贝
# cp ./config.json /takahome/bin

#     --progress=plain \ 老版本不支持这个选项
#    --no-cache \



# 如果问题是 BuildKit造成的？ 原因不明确。然后升级到docker最新版本尝试解决。
# docker builder prune -a -f

#BuildKit 支持 --network=none，这会让 Dockerfile 中 RUN 指令使用无网络环境 ???

# 5. 构建镜像（显示详细信息）
# DOCKER_BUILDKIT=0 \
sudo -E docker build \
    --network=host \
#     --network=none \
#     --progress=plain \
    -t takahome:$APPVERSION \
    -t takahome:latest \
    . 2>&1

if test $status -ne 0
    echo "err58386 docker build failure"
    exit 1
end



docker run --rm \
    --entrypoint fish \
    -v "$PWD/tetc/check_baidu.fish:/app/check.fish:ro" \
    takahome:latest \
    /app/check.fish

or exit 103

echo "step95570 takahome:latest check baidu ok"



echo "step29107 docker build success."
echo takahome version: $APPVERSION
#打印脚本结束时间
echo step97423 end time

if test -f "./zetc/common.fish"
    # print date. +8时区的时间
    TZ=UTC-8 date -Is
else
    date -Is
end



# sudo docker images
#     -t takahome:$(date +%Y%m%d-%H%M%S) \
#    --no-cache \

# 6. 验证镜像中的文件
#echo "=== 验证镜像中的文件 ==="

#  ls -la /app/ 2>/dev/null || echo "无法列出文件"

function __comment

fish脚本中
启动docker容器 运行某个脚本文件（文件在host文件系统中） 如果运行进程返回非零值 则退出脚本
如何写



end

