#!/usr/bin/env fish
# =============================================================

function log
    echo INS (date '+[%Y-%m-%d %H:%M:%S]') $argv
end

function require_env
    #用来确保环境变量存在并且不是空字符串
    for name in $argv
        if test -z "$$name"
            echo "err57794: environment variable $name is not set"
            exit 16
        end
    end
end

#-------------------------------------------------------

function user_start_database
#     pushd . > /dev/null

    require_env tki_home_dir tki_home_dir
    log "step63945 cd tki_home_dir=$tki_home_dir"

    set -l tkuser 1000

    cd $tki_home_dir &&\
    ls ./
    or exit 121

    if true
        #将database.env拷贝 不需要 restart.sh中已经处理。
        #cp ./database.env ./base/database.env

        sudo podman --version
        or exit 121

        if not sudo podman network exists dbsedb-net
            #如果不判断 而是简单的重复创建 将报告错误
            sudo podman network create dbsedb-net
            or exit 123
        end

        #todo 检测容器是否已经运行 如果已经运行 在通过用户交互 等待确认删除之后进行删除。否则只能停止安装。

        if true

        end

        #这是bind mount中会使用到的目录结构。该结构目录如果不存在会被podman以root创建，就会导致权限问题
        #解决办法是提前手动创建 避免podman自动创建。
        mkdir -p ./container/work ./container/user ./container/share &&\
        sudo chown -R $tkuser:$tkuser ./ &&\
        sudo chmod -R o+rX ./ &&\
        #下面开始启动容器
        log "step64061 base containers start begin" &&\
        fish -c 'cd ./base && bash ./restart.sh && bash ./init.sh' &&\
        #等待db等容器运行一段时间 服务完全初始化和启动
        log "step64061 base containers start end" &&\
        sleep 20s &&\
        fish -c 'bash ./restart.sh'
        or exit 124

    end

#     popd > /dev/null

end

function check_hello
    require_env tki_port tki_port

    sleep 20s
    curl -fsSL "http://localhost:$tki_port/takahome/hello"
    or exit 74

    log "step47838 curl check hello ok"


end


function __main__

    echo "tki_port=$tki_port"

    user_start_database

    check_hello

    echo "step67109 fish script end all ok."


end


__main__
