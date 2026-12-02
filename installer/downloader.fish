#!/usr/bin/env fish
function __doc
    本脚本不会读写env文件 or json file.
    ~/.takahome/installer.env

    installer.jar会读取env文件。

end
# 这个文件为了可靠性 不可太复杂。控制在300行之内。
export DLVersion=v0.1.10

#----------------------------------------------------------

function log
    #使用INS前缀是方便过滤查看
    echo INS (date '+[%Y-%m-%d %H:%M:%S]') $argv
end

function require_env
    #用来确保环境变量存在并且不是空字符串
    for name in $argv
        #注意这里的两个$$符号的用法！！！
        if test -z "$$name"
            echo "err57794: environment variable $name is not set"
            exit 16
        end
    end
end

function curl_download
    set -l url "$argv[1]"
    set -l output "$argv[2]"
    echo "url:$url output:$output"
    curl -fL --retry 5 --retry-delay 2 \
        -o "$output" "$url"
    or return $status
end






function hiddenSudoRefresh
    # 先验证 sudo 认证
    sudo -v
    or return $status

    # 避免重复启动
    if set -q sudo_refresh_pid
        kill $sudo_refresh_pid 2>/dev/null
        set -e sudo_refresh_pid
    end

    # 后台定期刷新

    # 这样写并不会返回。必须启用子shell才能达到目的。
    #     begin
    #         while true
    #             sleep 60
    #             sudo -n -v
    #             or break
    #         end
    #     end </dev/null >/dev/null 2>&1 &

    fish -c '
        while true
            sleep 60
            sudo -n -v
            or break
        end
    ' </dev/null >/dev/null 2>&1 &

    set -g sudo_refresh_pid $last_pid

    return 0
end


function cleanupSudoRefresh --on-event fish_exit
    if false
        log "step81722 cleanup begin" #关闭是防止干扰视线
    end
    if set -q sudo_refresh_pid
        kill $sudo_refresh_pid 2>/dev/null
        wait $sudo_refresh_pid 2>/dev/null
        set -e sudo_refresh_pid
    end
    if false
        log "step81722 cleanup end"
    end
end


function check_proxy

    if set -q https_proxy
        set -gx http_proxy "$https_proxy"

    else
        if set -q http_proxy
            set -gx https_proxy "$http_proxy"
        end
    end

end


#----------------------------------------------------------


function user_fetch_takahome

    function __doc

    end

    #pushd popd是为了保证cd不会影响函数之外。其实在本脚本中没有必要。
#     pushd . > /dev/null

    if set -q localUrl
#     localUrl被定义
#         gitUrl= localUrl+".git"
#         gitProxy=""
#         gitbranch=dev
        set -g gitUrl "$localUrl.git"
        set -g gitProxy ""
        set -g gitBranch "dev"

    else if set -q takaUrl

#     takaUrl被定义
#          https-proxy default is ""
#         gitUrl = takaUrl +".git"
#         gitProxy = https-proxy
#         gitbranch=main

        set -q https_proxy; or set -gx https_proxy ""

        #git clone https://github.com/dikinova/takahome.git
        set -g gitUrl "https://github.com/$takaUrl.git"
        set -g gitProxy "$https_proxy"
#         set -g gitBranch "dev" #后续改成 main
        set -q gitBranch; or set -gx gitBranch "main"


    else
        exit 77
    end


    if false
        # 设置变量c的值，优先使用环境变量a（如果a被设置） 否则使用环境变量b 再或者使用缺省值d 应该如何写
        set -q gitUrl; or set -gx gitUrl "https://github.com/xyz/def"

        # 如果环境变量a没有定义或者不存在 则设置a为缺省值 否则保持a不变 如何写
        set -q gitBranch; or set -gx gitBranch "main"

        set -q gitProxy; or set -gx gitProxy "$https_proxy"
    end

#     if set -q git_proxy
#         set -gx gitProxy $git_proxy
#     else if set -q https_proxy
#         set -gx gitProxy $https_proxy
#     else
#         set -gx gitProxy ""
#     end

    log "git proxy:$gitProxy url:$gitUrl branch:$gitBranch"


    # 开始正式下载和编译

    #此处是故意使用相对路径 让路径字符串问题更简单好处理
    mkdir -p ~/.install_takahome &&\
    cd ~/.install_takahome &&\
    rm -rf ./takahome &&\
    mkdir ./takahome &&\
    log "step69015 git clone start" &&\
    # Git 提供了专门的方式：Shallow Clone（浅克隆）+ Single Branch（单分支克隆）。
    https_proxy="$gitProxy" http_proxy="$gitProxy" \
        git clone --depth 1 --single-branch --branch "$gitBranch" "$gitUrl" ./takahome &&\
    log "step61153 git clone ok" &&\
    #begin download gradle
    export gradleUrl="https://services.gradle.org/distributions/gradle-9.1.0-bin.zip" &&\
    curl -fL \
        --connect-timeout 33 \
        --max-time 0 \
        --retry 55 \
        --retry-delay 3 \
        -C - -O \
        "$gradleUrl" &&\
    cp ./gradle*zip ./takahome/gradle/wrapper/ &&\
    log "step89382 gradle download ok"

    or exit 82
#         wget -T 30 -v -c



end

function build_installer
    cd ~/.install_takahome/takahome &&\
    rm -f ../install.jar &&\
    rm -f ./installer/installer.jar &&\
    ./gradlew :installer:shadowJar &&\
    cp -f ./installer/build/libs/installer-all.jar ./installer/installer.jar &&\
    ls -lh ./installer/installer.jar &&\
    java -jar ./installer/installer.jar --version &&\
    cp ./installer/installer.jar ../install.jar

    or exit 133

    #Fish 函数默认返回最后一条命令的退出码。所以return不需要再写。
    #return $status
end

function pull_images

    sudo -E podman pull docker.io/library/postgres:17 &&\
    sudo -E podman pull docker.io/library/redis:8.2 &&\
    sudo -E podman pull docker.io/library/solr:9.11

    ## podman pull docker.io/library/postgres:17

    or exit 144

end

function clean_files
    #clean files
    #仅仅删除两个目标。保留gradle*zip文件。
    mkdir -p ~/.install_takahome
    and cd ~/.install_takahome
    and rm -rf ./takahome
    and rm -f install.jar

    or exit 147
end

function build_all
    cd ~/.install_takahome/takahome &&\
    fish ./podman-build.fish &&\
    build_installer &&\
    log "step88163 build app images all ok"

    or exit 177
end


function __main__

    log "=================================================="
    log "takahome downloader DLVersion $DLVersion";
    log "=================================================="
    sleep 1s

    log "check sudo"
    and sudo -v
    or exit 1

    # 启动
    hiddenSudoRefresh

    log "check tools: java,podman"
    and java --version
    and podman --version
    and podman compose version
    and log "step98331 all tools installed"
    or exit 1

    check_proxy

    clean_files
    pull_images
    user_fetch_takahome
    build_all


    if false

        if set -q localUrl

            mkdir -p ~/.install_takahome
            and cd ~/.install_takahome
            and rm -f install.jar
            and https_proxy="$gitProxy" http_proxy="$gitProxy" \
                    curl_download "$localUrl/raw/branch/dev/installer/installer.jar" "install.jar"
            and ls -lh install.jar
            and echo "step37344 download install.jar"

            or exit 40


        else if set -q takaUrl

            exit 168 #unimplemented

        else
            exit 166
        end

        #不能在此处执行 否则可能在java中无法获取console
        # java -jar ./install.jar
    end


    log "step87097 downloader all ok"

    # 需要时主动停止
    cleanupSudoRefresh

end

__main__

