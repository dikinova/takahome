#!/usr/bin/env fish
function __doc
    本脚本不会读写env文件 or json file.
    ~/.takahome/installer.env

    installer.jar会读取env文件。

end
# 这个文件为了可靠性 不可太复杂。控制在300行之内。
export DLVersion=v0.1.17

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
    # 直接写begin。。。end。。不会返回。必须启用子shell才能达到目的。
    #     begin
    #        ....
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

function clean_files
    #clean files
    #仅仅删除两个目标。保留gradle*zip文件。
    mkdir -p ~/.install_takahome
    and cd ~/.install_takahome
#     and rm -rf ./takahome
    and rm -f install.jar

    or exit 147
end

function user_fetch_takahome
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

    log "git proxy:$gitProxy url:$gitUrl branch:$gitBranch"

    # 开始正式下载和编译


    if false
        #这个过程是没有问题的。只是git clone不能重复利用以前的下载。
        #此处是故意使用相对路径 让路径字符串问题更简单好处理
        cd ~/.install_takahome &&\
        rm -rf ./takahome &&\
        mkdir ./takahome &&\
        log "step69015 git clone start" &&\
        # Git 提供了专门的方式：Shallow Clone（浅克隆）+ Single Branch（单分支克隆）。
        https_proxy="$gitProxy" http_proxy="$gitProxy" \
            git clone --depth 1 --single-branch --branch "$gitBranch" "$gitUrl" ./takahome &&\
        log "step61153 git clone ok" &&\
        or exit 149
    end

    if true
        #我的建议： 你的安装程序可以采用 git init + git fetch + git checkout 的方式，
        #但不要把它理解为真正的断点续传。它的优势是失败后可以重新执行 fetch，并利用已经完整接收的 Git 对象。
        cd ~/.install_takahome &&\
        mkdir -p ./takahome &&\
        cd ./takahome
        or exit 173

        log "step69015 git clone start"

        if true
            git init
            git remote add origin $gitUrl
        end

        for i in (seq 1 10)
            sleep 3
            log "Git fetch attempt: $i"
            git fetch --all
            and break
        end

        or exit 189

        git checkout -B "$gitBranch" "origin/$gitBranch"

#         git checkout -B main origin/main
        or exit 149

        log "step61153 git clone ok"

    end


    if true
        #这个过程在实现上是没问题的。只是后来感觉不太需要这样的思路。暂时改变成最简单的下载方法。
        #但是！！ gradle下载zip文件的问题，不仅仅是速度的问题，而是需要设置properties否则无法连上。
        set gradleFile "gradle-9.1.0-bin.zip"

        cd ~/.install_takahome &&\
        log "step61153 gradle.zip download begin" &&\
        #begin download gradle.zip 该文件不会删除方便续传
        #奇怪的是 gradle网站似乎并不支持断线续传？！！！ 只能增加retry了
        #可能我看错了curl的输出 其实是支持的。
        export gradleUrl="https://services.gradle.org/distributions/$gradleFile" &&\
        curl -fL --connect-timeout 33 --max-time 0 \
            --retry 44 --retry-delay 5 \
            -C - -o "$gradleFile" \
            "$gradleUrl" &&\
        cp ./gradle*zip ./takahome/gradle/wrapper/ &&\
        #原来是如下的写法 是错误的 必须用双引号才能完成变量替换 分隔符改成|能避免/符号的错误
#         sed -i 's/^distributionUrl=.*/distributionUrl=$gradleFile/' \
        sed -i "s|^distributionUrl=.*|distributionUrl=$gradleFile|" \
            ./takahome/gradle/wrapper/gradle-wrapper.properties &&\
        log "step89382 gradle.zip download end"

        or exit 82
    end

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

    user_fetch_takahome
    build_all
    pull_images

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

