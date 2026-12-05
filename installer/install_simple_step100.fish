#!/usr/bin/env fish

#----------------------------------------------------------

if false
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
end

#----------------------------------------------------------

#获取当前执行的 Fish 脚本文件路径
set -l script_dir (path dirname (status filename))

source "$script_dir/install_common.fish"
or exit 6

#---------------------------------------------------------

function user_fetch_build_takahome_image
    #该函数已经不再使用

    #pushd popd是为了保证cd不会影响函数之外。其实在本脚本中没有必要。
#     pushd . > /dev/null

    #该函数仅仅跟 proxy配置有关系。proxy允许是空字符串。
    echo "tki_proxy=$tki_proxy"
    echo "tki_git_proxy=$tki_git_proxy"
    require_env tki_git_url tki_git_branch
    echo "url:$tki_git_url" "branch:$tki_git_branch"


    # 开始正式下载和编译

    #此处是故意使用相对路径 让路径字符串问题更简单好处理
    export tmpTakaDir="./tmp/takahome_tmp" &&\
    log "start fetch data $HOME/$tmpTakaDir" &&\
    sudo -E date -Is &&\
    sleep 3s &&\
    cd ~ &&\
    rm -rf $tmpTakaDir &&\
    mkdir -p $tmpTakaDir &&\
    log "step69015 git clone start" &&\
    # Git 提供了专门的方式：Shallow Clone（浅克隆）+ Single Branch（单分支克隆）。
    https_proxy="$tki_git_proxy" http_proxy="$tki_git_proxy" \
#         git clone --depth 1 --single-branch --branch main $repo_url $target_dir
        git clone --depth 1 --single-branch --branch "$tki_git_branch" "$tki_git_url" $tmpTakaDir &&\
#         git clone -b "$tki_git_branch" "$tki_git_url" $tmpTakaDir &&\
    log "step61153 git clone ok" &&\
    sudo -n -v &&\
    cd $tmpTakaDir &&\
    #build image的过程中 需要执行sudo 并持续下载很久 可能有数个小时的时间。
    fish ./podman-build.fish &&\
    log "step81068 build image ok" &&\
    sleep 3s &&\
    #检测是否能正常运行容器
    sudo podman run --rm -it localhost/takahome:latest hello &&\
    rm -rf ./* &&\
    log "step12797 say hello ok"
    or exit 63

#     popd > /dev/null

end

function user_copy_simple_dir
#     pushd . > /dev/null

    #复制内容到一个中间目录
    log "tki_home_dir=$tki_home_dir"
    require_env tki_home_dir tki_user
    cd $tki_home_dir
    or exit 77

    if true
        sudo podman create --name takahome_tmp localhost/takahome:latest &&\
        #cp命令是允许目标目录有数据的。此时仅仅会覆盖同名文件或者合并同名目录。
        sudo podman cp takahome_tmp:/app/example/simple/. . &&\
        sudo podman rm takahome_tmp &&\
        sudo chown -R $tki_user:$tki_user . &&\
        ls *.env &&\
        log "step50226 copy image simple dir. "
        or exit 87

    end

#     popd > /dev/null

end

function __main__
    log "step99957 script100 main start"

    sudo -n -v
    or exit 98

    require_env tki_subcmd

    #这个函数在java中运行 不会正常返回。只能注释掉。
    #hiddenSudoRefresh

    log "step55201"

    #已经在 downloader-fish中完成 不再需要。
    if false
        user_fetch_build_takahome_image
    end

    user_copy_simple_dir

    if test "$tki_subcmd" = "build"; or test "$tki_subcmd" = "simple"
#         echo "step87107 jump copy dir"
    else
#         user_copy_simple_dir
    end

    log "step21830 fish step100 script end all ok."
end

__main__
