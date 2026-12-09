function __doc

    在本地开发设备上运行。或者ssh terminal, tmux上运行均可。

    cd ../takahome && fish podman-build.fish

end

#打开脚本开关 错误则退出脚本
# status on-error

# 不要在本脚本中改动proxy设置。该脚本是自动化安装过程的一部分。
# source ./tetc/proxy_none.sh

source ./tetc/utils.fish

function sudop
    # sudo 自身的選項，直接交給原生 sudo
    #     if contains -- "$argv[1]" -v -k -l
    #         command sudo $argv
    #         return $status
    #     end

    set -l env_args
    for name in http_proxy https_proxy HTTP_PROXY HTTPS_PROXY ALL_PROXY NO_PROXY
        if set -q $name
            set -a env_args "$name=$$name"
        end
    end

    command sudo env $env_args $argv
end


export LANG=C.UTF-8
export LC_ALL=C.UTF-8

log "step11173 base image build begin"

source ./tetc/print_env.fish

if true
    # build docker_base image
    # sudo -E
    sudop podman build \
        --format docker \
        --network=host \
    #     --no-cache \
        --file Docker.base.dockerfile \
        -t takahome_base:latest \
        . 2>&1

    or exit 20
end

sudo -v
or exit 36

log "step11173 base image build end"
sleep 3s

log "step11173 app image build begin"
# 提取 appversion 并导出为环境变量
export APPVERSION=$(find ./src -type f -name "APPTITLE.kt" | xargs cat  | grep VERSION | grep -o '"[^"]*"' | tr -d '"')
echo "takahome version: $APPVERSION"

if false
    bash ./sbuild.sh
    or exit 45
end

if true
    source ./tetc/cleanup2.fish

    for i in (seq 1 10)
        log "build sbuild-container attempt: $i"
        sleep 5s
        source ./tetc/print_env.fish
        bash ./sbuild-container.sh
        and break
    end
    or exit 61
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


if false
    # 2. 检查构建产物
    echo "=== check build files ==="

    echo list build/distributions/
    ls -la build/distributions/ 2>/dev/null || echo "build/distributions/ not exist"
    echo list build/libs/
    ls -la build/libs/ 2>/dev/null || echo "build/libs/ not exist"


    log "step31571 app compiled ok"

    # 3. 查看 Docker 构建上下文
    echo "=== Docker print ==="
    ls -la | grep -E "(build|dist|target|lib)"

    # 4. 检查 .dockerignore
    echo "=== .dockerignore .dockerignore file ctt ==="
    cat .dockerignore 2>/dev/null || echo ".dockerignore not exist"

end

#本地文件拷贝
# cp ./config.json /takahome/bin

#     --progress=plain \ 老版本不支持这个选项
#    --no-cache \

# 如果问题是 BuildKit造成的？ 原因不明确。然后升级到docker最新版本尝试解决。
# docker builder prune -a -f

if true
    #BuildKit 支持 --network=none，这会让 Dockerfile 中 RUN 指令使用无网络环境 ???
    # 5. 构建镜像（显示详细信息）
    # DOCKER_BUILDKIT=0 \
    # sudo -E podman build \

    sudop podman build \
        --format docker \
        --network=host \
    #     --network=none \
    #     --progress=plain \
        -t takahome:$APPVERSION \
        -t takahome:latest \
        . 2>&1

    if test $status -ne 0
        echo "err58386 docker build failure"
        exit 53
    end

    log "step40104 app image build end"
    sleep 3s

end


if true

    sudo podman run --rm takahome:latest hello
    or exit 65
    echo "step95570 takahome:latest check hello ok"

    # sudo -E podman run --rm \
    #     --entrypoint fish \
    #     -v "$PWD/tetc/check_baidu.fish:/app/check.fish:ro" \
    #     takahome:latest \
    #     /app/check.fish

    # or exit 103
end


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


function __comment

    fish脚本中
    启动docker容器 运行某个脚本文件（文件在host文件系统中） 如果运行进程返回非零值 则退出脚本
    如何写




end

