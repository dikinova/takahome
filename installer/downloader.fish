#!/usr/bin/env fish
function __doc
    本脚本不会读写env文件 or json file.
    建議： 自定義退出碼盡量使用 1～125，避免與 Shell 或系統常用退出碼衝突。
    快速部署的整个过程中 仅仅使用英语 不要使用中文等语言。因为运行的操作系统可能不支持中文等locale。
end
#----------------------------------------------------------
export DLVersion=v1.0.28.a

# 这个文件为了可靠性 不可太复杂。控制在 500行 之内。
set -g gradleFile "gradle-9.1.0-bin.zip"

#----------------------------------------------------------
function sudop
    #ubuntu26中使用rust-sudo 于是禁用-E选项。fuck。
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

function sudoHiddenRefresh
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

function sudoCleanupRefresh --on-event fish_exit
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
    else if set -q http_proxy
        set -gx https_proxy "$http_proxy"
    else
        set -gx http_proxy ""
        set -gx https_proxy ""
    end
    log "step73136 https_proxy=$https_proxy"
end


function version_at_least
    # 参数：
    # $argv[1]：字符串数组（Fish list）
    # $argv[2]：最低 major
    # $argv[3]：最低 minor
    # $argv[4]：最低 patch

    set -l matched $argv[1]
    set -l req_ma $argv[2]
    set -l req_mi $argv[3]
    set -l req_pa $argv[4]

    # 查找 abcdefg 开头的行
#     set -l matched (string match -r '^abcdefg.*' -- $lines)

    if test (count $matched) -eq 0
        return 1
    end

    # 提取版本号
    set -l version (string match -r '[0-9]+\.[0-9]+\.[0-9]+' -- $matched[1])

    if test -z "$version"
        return 15
    end

    set -l parts (string split '.' $version)

    set -l ma $parts[1]
    set -l mi $parts[2]
    set -l pa $parts[3]

    # 逐级比较
    if test $ma -gt $req_ma
        return 0
    else if test $ma -lt $req_ma
        return 1
    end

    if test $mi -gt $req_mi
        return 0
    else if test $mi -lt $req_mi
        return 1
    end

    if test $pa -ge $req_pa
        return 0
    end

    return 1
end

function check_software
    log "check tools: java --version, sudo podman --version, sudo podman compose version"
    and java --version
    #这个程序可能给root安装的 所以必须使用sudo才能访问。
    and sudo podman --version
    #这里容易产生版本问题的是 podman-compose.这是python开发的，版本变化极快。也很不成熟。
    and sudo /usr/local/bin/podman-compose --version
    and log "step98331 java, podman, podman-compose installed"
    and sleep 3
    or exit 70

    if false
        #这个函数和功能已经迁移到kt代码之中。
        begin
            set -g matched (sudo podman --version | string match -r '^podman version.*')
            version_at_least matched 4 9 3
        end
        if test $status -ne 0
            log "docker version too low. $matched "
            exit 59
        end

        begin
            set -g matched (sudo /usr/local/bin/podman-compose --version | string match -r '^podman-compose version.*')
            version_at_least matched 1 6 0
        end
        if test $status -ne 0
            log "docker-compose version too low. $matched "
            exit 69
        end
    end

    # fish实现一个函数。参数之一是（字符串）数组 获取其中的 abcdefg开头的行。从中解析 12.34.56 这样的类似版本号的整数数值 分别是 _ma _mi _pa。函数第二个参数是 ma 第三个参数是mi 分别跟三个整数比较。返回是否版本不低于参数指定的版本
end

function get_linux_distro
    #识别当前系统是否是快速安装脚本支持的系统
    set -l osversion "Supported OS: ubuntu24.04 ubuntu26.04 debian13"
    set -l id (string match -r '^ID="?([^"]+)' < /etc/os-release)[2]
    set -l versionId (string match -r '^VERSION_ID="?([^"]+)' < /etc/os-release)[2]
    echo "os-release: $id:$versionId, $osversion"
    sleep 1
    switch "$id:$versionId"
        case ubuntu:24.04
#             echo ubuntu24
        case ubuntu:26.04
#             echo ubuntu26
        case 'debian:13'
#             echo debian13
        case fedora:44
#             echo fedora44
        case 'rocky:10.*'
              #echo rocky:10
        case '*'
            #函數的 return 不能用來返回字符串，只能返回退出狀態碼。
            return 1
    end
end

function check_podman_version
    # 写fish脚本的函数 调用 podman --version 会打印出 podman version 4.9.3 之类 然后提取其版本内容 （三个整数）
    set -l result (podman --version)
    or eixt 94
    echo $result | grep 'podman version'
end

#----------------------------------------------------------
function pull_images
    #sudo -E
    sudop podman pull docker.io/library/postgres:17 &&\
    sudop podman pull docker.io/library/redis:8.2 &&\
    sudop podman pull docker.io/library/solr:9.11 &&\
    sudop podman pull docker.io/nginx/nginx-unprivileged:alpine3.24
    or log "err84115 Failed to podman pull"; and exit 34
end

function clean_files
    #仅仅删除install.jar 保留gradle*zip文件 保留takahome目录
    mkdir -p ~/.install_takahome
    and cd ~/.install_takahome
    and rm -f install.jar
    or exit 95
end

function user_fetch_takahome
    if set -q localUrl
        #     localUrl被定义
        set -g gitUrl "$localUrl.git"
        set -g gitProxy ""
        set -q gitBranch; or set -gx gitBranch "dev"

    else if set -q takaUrl
        #     takaUrl被定义
        set -q https_proxy; or set -gx https_proxy ""
        #git clone https://github.com/dikinova/takahome.git
        set -g gitUrl "https://github.com/$takaUrl.git"
        set -g gitProxy "$https_proxy"
        set -q gitBranch; or set -gx gitBranch "main"
    else
        log "must set env: takaUrl or localUrl"
        exit 60
    end

    if false
        # 设置变量c的值，优先使用环境变量a（如果a被设置） 否则使用环境变量b 再或者使用缺省值d 应该如何写
        set -q gitUrl; or set -gx gitUrl "https://github.com/xyz/def"
        # 如果环境变量a没有定义或者不存在 则设置a为缺省值 否则保持a不变 如何写
        set -q gitBranch; or set -gx gitBranch "main"
        set -q gitProxy; or set -gx gitProxy "$https_proxy"
    end

    log "step47866 git. url:$gitUrl branch:$gitBranch proxy:$gitProxy"
    # 开始正式下载和编译
    if false
        #这个过程是没有问题的。只是git clone不能重复利用以前的下载。已经改成使用复杂的 git init+git fetch的方法。
        #此处是故意使用相对路径 让路径字符串问题更简单好处理
        cd ~/.install_takahome &&\
        rm -rf ./takahome &&\
        mkdir ./takahome &&\
        log "step69015 git clone start" &&\
        # Git 提供了专门的方式：Shallow Clone（浅克隆）+ Single Branch（单分支克隆）。
        https_proxy="$gitProxy" http_proxy="$gitProxy" \
            git clone --depth 1 --single-branch --branch "$gitBranch" "$gitUrl" ./takahome &&\
        log "step61153 git clone ok"
        or exit 44
    end

    if true
        #我的建议： 你的安装程序可以采用 git init + git fetch + git checkout 的方式，
        #但不要把它理解为真正的断点续传。它的优势是失败后可以重新执行 fetch，并利用已经完整接收的 Git 对象。
        cd ~/.install_takahome &&\
        mkdir -p ./takahome &&\
        cd ./takahome
        or exit 53

        log "step69015 git clone start"
        if true
            git init
            git remote add origin $gitUrl
        end

        for i in (seq 1 10)
            if test $i -gt 1
                sleep 3
            end
            log "Git fetch attempt: $i"
            git fetch --all
            and break
        end
        or exit 69
        # 如果当前已经在main branch 但是再次执行git checkout -B main origin/main 会发生什么
        # 也是合法的，不会因为已经在 main 而报错。增加--force会覆盖working dir中的数据。
        git checkout --force -B "$gitBranch" "origin/$gitBranch"
        and log "step61153 git checkout $gitBranch ok"
        and git log -1 --format='%D %H'
        or exit 75

        sleep 5
    end

    if true
        #这个过程在实现上是没问题的。只是后来感觉不太需要这样的思路。暂时改变成最简单的下载方法。
        #但是！！ gradle下载zip文件的问题，不仅仅是速度的问题，而是需要设置properties否则无法连上。
        cd ~/.install_takahome &&\
        log "step61153 gradle.zip download begin" &&\
        #begin download gradle.zip 该文件不会删除 方便续传
        #奇怪的是 gradle网站似乎并不支持断线续传？！！！ 只能增加retry了
        #可能我看错了curl的输出 其实是支持的。
        export gradleUrl="https://services.gradle.org/distributions/$gradleFile" &&\
        curl -fSL --connect-timeout 33 --max-time 0 \
            --retry 44 --retry-delay 5 \
            -O -C - \
            "$gradleUrl" &&\
        cp ./gradle*zip ./takahome/gradle/wrapper/ &&\
        #替换为相对路径 zip文件放在wrapper目录下即可
        #原来是如下的写法 是错误的 必须用双引号才能完成变量替换 分隔符改成|能避免/符号的错误
#         sed -i 's/^distributionUrl=.*/distributionUrl=$gradleFile/' \
        sed -i "s|^distributionUrl=.*|distributionUrl=$gradleFile|" \
            ./takahome/gradle/wrapper/gradle-wrapper.properties &&\
        log "step89382 gradle.zip download end"

        or exit 82
    end

end

function build_installer
    cd ~/.install_takahome/takahome
    and ./gradlew :installer:shadowJar
    and cp -f ./installer/build/libs/installer-all.jar ../install.jar
    and cd ~/.install_takahome
    and ls -lh ./install.jar
    java -jar ./install.jar --version

    or exit 16
    #Fish 函数默认返回最后一条命令的退出码。所以return不需要再写。
    #return $status
end

function build_images
    cd ~/.install_takahome/takahome &&\
    #这是一个外部脚本。
    fish ./podman-build.fish &&\
    log "step88163 build app images all ok"

    or exit 27
end

function __main__
    log "=================================================="
    log "Takahome downloader script, version $DLVersion"
    log "=================================================="
    sleep 1s

    #     export PATH=/usr/local/bin:$PATH

    if true
        export LANG=C.UTF-8
        export LC_ALL=C.UTF-8

        #下面是fish脚本的标准写法
        set -x LANG C.UTF-8
        set -x LC_ALL C.UTF-8
    end

    if true
        #distro 的值就是函數 get_linux_distro 的輸出結果（stdout）。
        set -l distro (get_linux_distro)
        if test $status -ne 0
            log "Unsupported Linux distribution. $distro"
            exit 60
        end
        log "step92999 Current distro: $distro"
    end

    log "check sudo"
    sudo -v
    or exit 40
    # 启动
    sudoHiddenRefresh

    check_software
    check_proxy

    clean_files
    user_fetch_takahome
    build_images
    build_installer

    if true
        pull_images
    end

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
            exit 74 #unimplemented
        else
            exit 76
        end

        #不能在此处执行 否则可能在java中无法获取console
        # java -jar ./install.jar
    end

    log "step87097 downloader all end"
    # 需要时主动停止
    sudoCleanupRefresh
end

__main__