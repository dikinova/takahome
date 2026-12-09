#!/usr/bin/env fish
# =============================================================

#获取当前执行的 Fish 脚本文件路径
set -l script_dir (path dirname (status filename))

source "$script_dir/install_common.fish"
or exit 6

#-------------------------------------------------------

function user_start_database
#     pushd . > /dev/null

    require_env tki_home_dir tki_home_dir
    log "step63945 cd tki_home_dir=$tki_home_dir"

    set -l tkuser 1000

    cd $tki_home_dir &&\
    ls ./
    or exit 22

    if true
        #将database.env拷贝 不需要 restart.sh中已经处理。
        #cp ./database.env ./base/database.env

#         sudo podman --version
#         or exit 29

        if not sudo podman network exists dbsedb-net
            #如果不判断 而是简单的重复创建 将报告错误
            sudo podman network create dbsedb-net
            or exit 34
        end

        #todo 检测容器是否已经运行 如果已经运行 在通过用户交互 等待确认删除之后进行删除。否则只能停止安装。
        #可以加在 step100 脚本中。


        if true

        end

        #这是bind mount中会使用到的目录结构。该结构目录如果不存在会被podman以root创建，就会导致权限问题
        #解决办法是提前手动创建 避免podman自动创建。
        mkdir -p ./container/{work,user,share,index} &&\
        sudo chown -R $tkuser:$tkuser ./ &&\
        sudo chmod -R o+rwX ./ &&\
        #下面开始启动容器
        log "step64061 base containers start begin" &&\
        #sudo 的認證有效期不是保存在 fish 進程內，而是由 sudo 的 timestamp 機制管理，通常以用戶和終端（TTY）等因素區分。
        #子shell也在sudo有效期内。
        fish -c 'cd ./base && bash ./restart.sh && sleep 10s && bash ./init.sh' &&\
        #等待db等容器运行一段时间 服务完全初始化和启动
        log "step64061 base containers start end" &&\
        sleep 30s &&\
        log "step64061 app containers start begin" &&\
        fish -c 'bash ./restart.sh' &&\
        log "step64061 app containers start end"

        or exit 59

    end

#     popd > /dev/null
end

function print_info
    #如果希望任意一条命令失败都退出：
    begin
        log "takahome dir: $tki_home_dir"
        log "password: $tki_password"
        log "open takahome: http://localhost:$tki_port/takahome/public/hello"
    end
    or exit 74
end

function check_hello
    require_env tki_port tki_port

    set wanPort (math $tki_port + 1)

    print_info
    log "wait 20s to check hello"
    sleep 20s
    set -l result (curl -fsSL "http://localhost:$tki_port/takahome/hello")
    or exit 84

    set -l result (curl -fsSL "http://localhost:$wanPort/takahome/public/hello")
    or exit 90

    log "step47838 curl check hello ok"
end


function wait_takahome_ready

    function _doc
        #不仅仅简单检测 还要检测api/info 返回的json的 runLevel errCnt的数值是否正常。60秒之内达到目标。

        写一个fish函数
        获取 curl http://localhost:1234/takahome/api/info?format=env 的返回结果 （纯文本）
        判断 返回的文本中 是否包含 abcdef的行
        如果不存在 则等待 2s 循环调用 如果存在 则退出循环
        累计调用超过 60秒
        如果超时仍然没有满足条件 则exit 85

    end

    require_env tki_port tki_port

    print_info

    set -l elapsed 0

    while test $elapsed -lt 60
        #result是一个数组。多行文本。
        set -l result (curl -fsSL "http://localhost:$tki_port/takahome/api/info?format=env" 2>/dev/null)

        if test $status -eq 0
            if string match -q 'runLevel=99' -- $result; and \
               string match -q 'runLevel=99' -- $result; and \
               string match -q 'errCnt=0' -- $result
                #成功返回 并完全匹配 则退出循环
                log "Takahome is ready."
                return 0
            end
        end

        sleep 2
        set elapsed (math $elapsed + 2)
    end

    log "Takahome startup timeout after 60 seconds." >&2
    exit 30
end


function __main__

    echo "tki_port=$tki_port"

    user_start_database

    check_hello

    wait_takahome_ready

    echo "step67109 fish script end all ok."

end

__main__
