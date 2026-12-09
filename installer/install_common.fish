
set -g tkhBaseProj "dksedb"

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

#------------------------------------------------

function pm_check_volume

    function __doc
        幾個細節
        1. set -l volumes：建立函數區域變數，正確。
        2. string match -q：-q 表示 quiet，只返回退出碼，不輸出匹配結果。
        3. --：結束選項解析，避免 pattern 或參數被誤認為選項。
        4. $volumes：Fish 會將 list 展開成多個參數，因此會逐一匹配每個 volume 名稱。

    end

    set -l volumes (sudo podman volume ls --format '{{.Name}}' | string match "$tkhBaseProj*")

    if test (count $volumes) -gt 0
        return 1
#         sudo podman volume rm $volumes
    else
        return 0
    end

#     set -l volumes (sudo podman volume ls --format '{{.Name}}')
#
#     if string match -q "$tkhBaseProj*" -- $volumes
#         return 1
#     else
#         return 0
#     end

end

function pm_remove_volume

    log "delete all base volumes"

    log "rm containers "
    sudo podman rm -f (sudo podman ps -aq --filter "name=^$tkhBaseProj")

    set -l volumes (sudo podman volume ls --format '{{.Name}}' | string match "$tkhBaseProj*")

    if test (count $volumes) -gt 0
        sudo podman volume rm $volumes
    end

    return 0

    #sudo podman volume ls -q | grep "^$tkhBaseProj" | xargs -r sudo podman volume rm

end


function pm_remove_all

    echo 停止和删除所有 名称dkse开头的容器
    sudo podman rm -f (sudo podman ps -aq --filter "name=^dksedb")
    sudo podman rm -f (sudo podman ps -aq --filter "name=^dkse")
    # 打印 Error: you must provide at least one name or id。 是否应该提前stop 然后rm？

    # sudo podman volume ls
    # DRIVER      VOLUME NAME
    # local       dksedb_pgsql-data
    # local       dksedb_redis-data/
    # local       dksedb_solr-data
    echo 删除所有database使用volumes
    sudo podman volume ls -q | grep '^dksedb' | xargs -r sudo podman volume rm


end




function __doc__

    fish脚本中
    source ./abc.fish
    这个命令是相对什么路径？ 如果在脚本中打印这个路径？

        如果你的目的是让安装脚本切换工作目录，应该使用 cd，而不是直接修改 PWD。



end